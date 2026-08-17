package com.example.data.local

import androidx.room.*
import com.example.model.PairedPc
import kotlinx.coroutines.flow.Flow

@Dao
interface PairedPcDao {
    @Query("SELECT * FROM paired_pcs ORDER BY createdAt DESC")
    fun getAllPcs(): Flow<List<PairedPc>>

    @Query("SELECT * FROM paired_pcs WHERE id = :id LIMIT 1")
    suspend fun getPcById(id: String): PairedPc?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPc(pc: PairedPc)

    @Delete
    suspend fun deletePc(pc: PairedPc)
}
