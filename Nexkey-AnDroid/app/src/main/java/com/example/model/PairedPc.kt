package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "paired_pcs")
data class PairedPc(
    @PrimaryKey val id: String,
    val name: String,
    val ip: String,
    val port: Int,
    val pairingSecret: String,
    val userName: String,
    val method: String,
    val createdAt: Long = System.currentTimeMillis()
)
