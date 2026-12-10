package com.example.athletiq.feature.training.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.athletiq.feature.training.data.local.entity.InjuryRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InjuryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInjuryRecord(injury: InjuryRecordEntity): Long

    @Query("DELETE FROM injury_records")
    suspend fun clearAllInjuries(): Int

    @Query("SELECT COUNT(*) FROM injury_records")
    suspend fun getInjuryCount(): Int

    @Query("SELECT * FROM injury_records ORDER BY injuryDate DESC")
    fun getAllInjuryRecords(): Flow<List<InjuryRecordEntity>>

    @Query("SELECT * FROM injury_records WHERE LOWER(username) = LOWER(:username) ORDER BY injuryDate DESC")
    fun getAllInjuryRecordsForUser(username: String): Flow<List<InjuryRecordEntity>>

    @Query("SELECT * FROM injury_records WHERE isRecovered = 0 ORDER BY injuryDate DESC LIMIT 1")
    suspend fun getLatestActiveInjury(): InjuryRecordEntity?

    @Query("SELECT * FROM injury_records WHERE LOWER(username) = LOWER(:username) AND isRecovered = 0 ORDER BY injuryDate DESC LIMIT 1")
    suspend fun getLatestActiveInjuryForUser(username: String): InjuryRecordEntity?

    @Query("UPDATE injury_records SET isRecovered = 1 WHERE id = :id")
    suspend fun markInjuryAsRecovered(id: Long): Int
}