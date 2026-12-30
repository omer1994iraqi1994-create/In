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

    @Query("SELECT * FROM recovery_cases ORDER BY lastUpdatedMillis DESC")
    suspend fun getAllCasesSnapshot(): List<RecoveryCaseEntity>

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

    @Query("SELECT * FROM appeals ORDER BY createdAtMillis DESC")
    suspend fun getAllAppealsSnapshot(): List<AppealEntity>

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
    @Query("SELECT * FROM cyber_scans ORDER BY timestampMillis DESC LIMIT 50")
    fun observeCyberScans(): Flow<List<CyberScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCyberScan(entity: CyberScanEntity): Long

    // Vision Scans
    @Query("SELECT * FROM vision_scans ORDER BY timestampMillis DESC LIMIT 30")
    fun observeVisionScans(): Flow<List<VisionScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisionScan(entity: VisionScanEntity): Long

    @Query("DELETE FROM vision_scans WHERE id = :id")
    suspend fun deleteVisionScanById(id: Long)

    // --- TITAN X ∞ v2: Vault Files ---
    @Query("SELECT * FROM vault_files ORDER BY lastScannedMillis DESC")
    fun observeVaultFiles(): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files ORDER BY lastScannedMillis DESC")
    suspend fun getAllVaultFilesSnapshot(): List<VaultFileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultFiles(files: List<VaultFileEntity>)

    @Update
    suspend fun updateVaultFile(file: VaultFileEntity)

    @Query("DELETE FROM vault_files")
    suspend fun clearVaultFiles()

    @Query("DELETE FROM vault_files WHERE id = :id")
    suspend fun deleteVaultFileById(id: Long)

    // --- Security Alerts ---
    @Query("SELECT * FROM security_alerts ORDER BY timestampMillis DESC LIMIT 50")
    fun observeSecurityAlerts(): Flow<List<SecurityAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecurityAlert(alert: SecurityAlertEntity): Long

    @Query("UPDATE security_alerts SET isResolved = :resolved WHERE id = :id")
    suspend fun setSecurityAlertResolved(id: Long, resolved: Boolean)

    @Query("DELETE FROM security_alerts WHERE id = :id")
    suspend fun deleteSecurityAlertById(id: Long)

    // --- Automation Rules ---
    @Query("SELECT * FROM automation_rules ORDER BY id ASC")
    fun observeAutomationRules(): Flow<List<AutomationRuleEntity>>

    @Query("SELECT * FROM automation_rules")
    suspend fun getAutomationRulesSnapshot(): List<AutomationRuleEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedAutomationRules(rules: List<AutomationRuleEntity>)

    @Query("UPDATE automation_rules SET isEnabled = :enabled WHERE id = :id")
    suspend fun setAutomationRuleEnabled(id: String, enabled: Boolean)

    @Query("UPDATE automation_rules SET lastRunMillis = :timestamp, lastResultSummary = :summary WHERE id = :id")
    suspend fun updateAutomationRuleRun(id: String, timestamp: Long, summary: String)

    // --- User-Controlled AI Memories ---
    @Query("SELECT * FROM user_memories ORDER BY updatedAtMillis DESC")
    fun observeUserMemories(): Flow<List<UserMemoryEntity>>

    @Query("SELECT * FROM user_memories WHERE isEnabled = 1 ORDER BY updatedAtMillis DESC")
    suspend fun getEnabledMemoriesSnapshot(): List<UserMemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserMemory(memory: UserMemoryEntity): Long

    @Query("UPDATE user_memories SET isEnabled = :enabled WHERE id = :id")
    suspend fun setUserMemoryEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM user_memories WHERE id = :id")
    suspend fun deleteUserMemoryById(id: Long)
}
