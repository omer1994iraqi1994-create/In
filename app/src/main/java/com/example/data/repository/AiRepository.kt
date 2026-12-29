package com.example.data.repository

import com.example.data.local.RecoveryCaseEntity
import com.example.data.model.AppealTone
import com.example.data.model.CaseAssessment
import com.example.data.model.GeneratedAppeal
import com.example.data.model.IssueType
import com.example.data.model.ReplyAnalysis
import com.example.data.model.VisionAnalysisResult

/**
 * Single AI repository boundary routing all intelligent features:
 * Vision analysis, Appeal drafting, Reply analysis, Case assessment, and Iraqi/Arabic/English Chat.
 */
interface AiRepository {
    val isLiveGeminiEnabled: Boolean

    suspend fun analyzeScreenshot(
        imageUri: String,
        platformId: String,
        userNote: String,
        isArabic: Boolean
    ): VisionAnalysisResult

    suspend fun generateAppeal(
        platformId: String,
        handle: String,
        issueType: IssueType,
        languageCode: String,
        tone: AppealTone,
        factualDetails: String,
        truthConfirmed: Boolean
    ): GeneratedAppeal

    suspend fun analyzeSupportReply(
        platformId: String,
        replyText: String,
        isArabic: Boolean
    ): ReplyAnalysis

    suspend fun sendChatMessage(
        message: String,
        attachedImageUri: String?,
        linkedCase: RecoveryCaseEntity?,
        isArabic: Boolean
    ): String

    fun assessCase(caseEntity: RecoveryCaseEntity): CaseAssessment
}
