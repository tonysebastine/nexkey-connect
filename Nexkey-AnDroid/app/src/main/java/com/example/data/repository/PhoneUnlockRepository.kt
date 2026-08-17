package com.example.data.repository

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import com.example.data.local.PairedPcDao
import com.example.data.local.UnlockLogDao
import com.example.model.PairedPc
import com.example.model.UnlockLog
import com.example.security.CryptoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

class PhoneUnlockRepository(
    private val context: Context,
    private val pairedPcDao: PairedPcDao,
    private val unlockLogDao: UnlockLogDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var serverSocket: ServerSocket? = null
    private var isRunning = false

    val pairedPcs: Flow<List<PairedPc>> = pairedPcDao.getAllPcs()
    val recentLogs: Flow<List<UnlockLog>> = unlockLogDao.getRecentLogs()

    companion object {
        private const val PACKET_HEADER: Long = -0x24f9a53850205b34L // 0xDB065AC7AFDFA4CC as signed Long
        private const val PACKET_ID_PAIR_INIT: Short = 0x50
        private const val PACKET_ID_PAIR_RESPONSE: Short = 0x51
        private const val PACKET_ID_UNLOCK_REQUEST: Short = 0xB1
        private const val PACKET_ID_UNLOCK_RESPONSE: Short = 0xB2

        private const val UDP_DISCOVERY_PORT = 43297
        private const val LOCAL_TCP_PORT = 43298
    }

    fun startServer(onUnlockRequested: (pcName: String, username: String, onAuthResult: (Boolean) -> Unit) -> Unit) {
        if (isRunning) return
        isRunning = true
        scope.launch {
            try {
                serverSocket = ServerSocket(LOCAL_TCP_PORT)
                Log.d("PhoneUnlockRepository", "TCP Server started on port $LOCAL_TCP_PORT")
                while (isRunning) {
                    val socket = serverSocket?.accept()
                    if (socket != null) {
                        launch { handleClientSocket(socket, onUnlockRequested) }
                    }
                }
            } catch (e: Exception) {
                Log.e("PhoneUnlockRepository", "Server error", e)
            }
        }
    }

    fun stopServer() {
        isRunning = false
        serverSocket?.close()
        serverSocket = null
    }

    private suspend fun handleClientSocket(
        socket: Socket,
        onUnlockRequested: (pcName: String, username: String, onAuthResult: (Boolean) -> Unit) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            val input = socket.getInputStream()
            val output = socket.getOutputStream()

            val packet = readPacket(input) ?: return@withContext
            if (packet.packetId == PACKET_ID_UNLOCK_REQUEST) {
                val jsonStr = String(packet.data, Charsets.UTF_8)
                val json = JSONObject(jsonStr)
                val deviceId = json.getString("deviceId")
                val encDataHex = json.getString("encData")

                val pairedPc = pairedPcDao.getPcById(deviceId)
                if (pairedPc == null) {
                    sendUnlockResponse(output, "NOT_PAIRED", null, "")
                    return@withContext
                }

                val encDataBytes = hexToBytes(encDataHex)
                val decDataBytes = CryptoManager.decryptAESPacket(encDataBytes, pairedPc.pairingSecret)
                if (decDataBytes == null) {
                    sendUnlockResponse(output, "DATA_ERROR", null, "")
                    return@withContext
                }

                val decDataJson = JSONObject(String(decDataBytes, Charsets.UTF_8))
                val user = decDataJson.getString("user")
                val unlockToken = decDataJson.getString("unlockToken")

                withContext(Dispatchers.Main) {
                    onUnlockRequested(pairedPc.name, user) { success ->
                        scope.launch {
                            if (success) {
                                val respData = JSONObject().apply {
                                    put("unlockToken", unlockToken)
                                    put("passwordKey", pairedPc.pairingSecret) // Or password key from pair
                                }
                                val encResp = CryptoManager.encryptAESPacket(
                                    respData.toString().toByteArray(Charsets.UTF_8),
                                    pairedPc.pairingSecret
                                )
                                sendUnlockResponse(output, "", encResp, pairedPc.pairingSecret)
                                unlockLogDao.insertLog(
                                    UnlockLog(
                                        pcId = deviceId,
                                        pcName = pairedPc.name,
                                        status = "SUCCESS",
                                        detail = "Unlocked successfully for $user"
                                    )
                                )
                            } else {
                                sendUnlockResponse(output, "CANCEL", null, "")
                                unlockLogDao.insertLog(
                                    UnlockLog(
                                        pcId = deviceId,
                                        pcName = pairedPc.name,
                                        status = "CANCEL",
                                        detail = "Biometrics rejected or cancelled"
                                    )
                                )
                            }
                            socket.close()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("PhoneUnlockRepository", "Error handling socket client", e)
            socket.close()
        }
    }

    private fun sendUnlockResponse(output: OutputStream, error: String, encData: ByteArray?, secret: String) {
        val respJson = JSONObject().apply {
            put("error", error)
            put("encData", if (encData != null) bytesToHex(encData) else "")
        }
        val dataBytes = respJson.toString().toByteArray(Charsets.UTF_8)
        writePacket(output, PACKET_ID_UNLOCK_RESPONSE, dataBytes)
    }

    suspend fun pairWithPc(qrString: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val qrJson = JSONObject(qrString)
            val encKey = qrJson.getString("encKey")
            val serverId = qrJson.optString("serverId")
            var ip = qrJson.optString("ip")
            var port = qrJson.optInt("port")

            if (ip.isEmpty() && serverId.isNotEmpty()) {
                val resolvedTarget = resolveServerViaUDP(serverId, encKey) ?: return@withContext Result.failure(Exception("Could not resolve PC over network"))
                ip = resolvedTarget.first
                port = resolvedTarget.second
            }

            val socket = Socket(ip, port)
            val output = socket.getOutputStream()
            val input = socket.getInputStream()

            val localIp = getLocalIpAddress() ?: "127.0.0.1"
            val deviceName = android.os.Build.MODEL
            val deviceUUID = UUID.randomUUID().toString()

            val pairInitJson = JSONObject().apply {
                put("protoVersion", "1.0")
                put("deviceUUID", deviceUUID)
                put("deviceName", deviceName)
                put("ipAddress", localIp)
                put("tcpPort", LOCAL_TCP_PORT)
                put("udpPort", 0)
                put("udpManualPort", 0)
                put("cloudToken", "")
            }

            val plainBytes = pairInitJson.toString().toByteArray(Charsets.UTF_8)
            val encBytes = CryptoManager.encryptAESPacket(plainBytes, encKey)

            writePacket(output, PACKET_ID_PAIR_INIT, encBytes)

            val respPacket = readPacket(input) ?: return@withContext Result.failure(Exception("No response from PC"))
            val decRespBytes = CryptoManager.decryptAESPacket(respPacket.data, encKey) ?: return@withContext Result.failure(Exception("Failed to decrypt pairing response"))

            val respJson = JSONObject(String(decRespBytes, Charsets.UTF_8))
            val errMsg = respJson.optString("errMsg", "")
            if (errMsg.isNotEmpty()) {
                return@withContext Result.failure(Exception("Pairing failed: $errMsg"))
            }

            val dataObj = respJson.getJSONObject("data")
            val deviceId = dataObj.getString("deviceId")
            val pcName = dataObj.getString("deviceName")
            val userName = dataObj.getString("userName")
            val passwordKey = dataObj.getString("passwordKey")
            val method = dataObj.getString("pairingMethod")

            val pairedPc = PairedPc(
                id = deviceId,
                name = pcName,
                ip = ip,
                port = port,
                pairingSecret = encKey,
                userName = userName,
                method = method
            )

            pairedPcDao.insertPc(pairedPc)
            unlockLogDao.insertLog(
                UnlockLog(
                    pcId = deviceId,
                    pcName = pcName,
                    status = "SUCCESS",
                    detail = "Paired successfully with $userName"
                )
            )

            socket.close()
            Result.success(pcName)
        } catch (e: Exception) {
            Log.e("PhoneUnlockRepository", "Pairing error", e)
            Result.failure(e)
        }
    }

    private suspend fun resolveServerViaUDP(targetServerId: String, encKey: String): Pair<String, Int>? = withContext(Dispatchers.IO) {
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket(UDP_DISCOVERY_PORT).apply {
                soTimeout = 10000 // 10 seconds timeout
            }
            val buffer = ByteArray(2048)
            val packet = DatagramPacket(buffer, buffer.size)

            val startTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - startTime < 10000) {
                socket.receive(packet)
                val payload = ByteArray(packet.length)
                System.arraycopy(buffer, 0, payload, 0, packet.length)

                val decBytes = CryptoManager.decryptAESPacket(payload, encKey)
                if (decBytes != null) {
                    val json = JSONObject(String(decBytes, Charsets.UTF_8))
                    val serverId = json.getString("serverId")
                    if (serverId == targetServerId) {
                        val ip = json.getString("ip")
                        val port = json.getInt("port")
                        return@withContext Pair(ip, port)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("PhoneUnlockRepository", "UDP discovery error", e)
        } finally {
            socket?.close()
        }
        null
    }

    private fun readPacket(input: InputStream): PacketData? {
        val headerBuf = ByteArray(8)
        if (readFully(input, headerBuf) != 8) return null
        val header = ByteBuffer.wrap(headerBuf).order(ByteOrder.BIG_ENDIAN).long
        if (header != PACKET_HEADER) return null

        val idBuf = ByteArray(2)
        if (readFully(input, idBuf) != 2) return null
        val packetId = ByteBuffer.wrap(idBuf).order(ByteOrder.BIG_ENDIAN).short

        val lenBuf = ByteArray(2)
        if (readFully(input, lenBuf) != 2) return null
        val len = ByteBuffer.wrap(lenBuf).order(ByteOrder.BIG_ENDIAN).short.toInt() and 0xFFFF

        val dataBuf = ByteArray(len)
        if (readFully(input, dataBuf) != len) return null

        return PacketData(packetId, dataBuf)
    }

    private fun writePacket(output: OutputStream, packetId: Short, data: ByteArray) {
        val headerBytes = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN).putLong(PACKET_HEADER).array()
        val idBytes = ByteBuffer.allocate(2).order(ByteOrder.BIG_ENDIAN).putShort(packetId).array()
        val lenBytes = ByteBuffer.allocate(2).order(ByteOrder.BIG_ENDIAN).putShort(data.size.toShort()).array()

        output.write(headerBytes)
        output.write(idBytes)
        output.write(lenBytes)
        output.write(data)
        output.flush()
    }

    private fun readFully(input: InputStream, buffer: ByteArray): Int {
        var bytesRead = 0
        while (bytesRead < buffer.size) {
            val result = input.read(buffer, bytesRead, buffer.size - bytesRead)
            if (result == -1) break
            bytesRead += result
        }
        return bytesRead
    }

    private fun getLocalIpAddress(): String? {
        val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val ipAddress = wifiManager.connectionInfo.ipAddress
        return if (ipAddress == 0) null else {
            String.format(
                "%d.%d.%d.%d",
                ipAddress and 0xff,
                ipAddress >> 8 and 0xff,
                ipAddress >> 16 and 0xff,
                ipAddress >> 24 and 0xff
            )
        }
    }

    private fun hexToBytes(hex: String): ByteArray {
        val result = ByteArray(hex.length / 2)
        for (i in result.indices) {
            result[i] = hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        return result
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }

    data class PacketData(val packetId: Short, val data: ByteArray)
}
