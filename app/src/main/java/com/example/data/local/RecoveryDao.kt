package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecoveryDao {
    // Recovery Cases
    @Query("SELECT * FROM recovery_cases ORDER BY lastUpdatedMillis DESC")
    fun observeCases(): Flow<List<RecoveryCaseEntity>>

    @Query("SELECT * FROM recovery_cases WHERE id = :caseId LIMIT 1")
    fun observeCaseById(caseId: Long): Flow<RecoveryCaseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(entity: RecoveryCaseEntity): Long

    @Update
    suspend fun updateCase(entity: RecoveryCaseEntity)

    @Delete
    suspend fun deleteCase(entity: RecoveryCaseEntity)

    // Case Action Timeline
    @Query("SELECT * FROM case_actions WHERE caseId = :caseId ORDER BY timestampMillis DESC")
    fun observeActionsForCase(caseId: Long): Flow<List<CaseActionEntity>>

    @Query("SELECT * FROM case_actions ORDER BY timestampMillis DESC")
    fun observeAllActions(): Flow<List<CaseActionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(entity: CaseActionEntity): Long

    // Appeals
    @Query("SELECT * FROM appeals ORDER BY createdAtMillis DESC")
    fun observeAppeals(): Flow<List<AppealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppeal(entity: AppealEntity): Long

    @Query("DELETE FROM appeals WHERE id = :id")
    suspend fun deleteAppealById(id: Long)

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY timestampMillis ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(entity: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()

    // Cyber Scans
    @Query("SELECT * FROM cyber_scans ORDER BY timestampMillis DESC LIMIT 30")
    fun observeCyberScans(): Flow<List<CyberScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCyberScan(entity: CyberScanEntity): Long

    // Vision Scans
    @Query("SELECT * FROM vision_scans ORDER BY timestampMillis DESC LIMIT 20")
    fun observeVisionScans(): Flow<List<VisionScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisionScan(entity: VisionScanEntity): Long

    @Query("DELETE FROM vision_scans WHERE id = :id")
    suspend fun deleteVisionScanById(id: Long)
}
