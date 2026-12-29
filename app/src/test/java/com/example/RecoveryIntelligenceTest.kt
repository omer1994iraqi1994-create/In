package com.example

import com.example.data.local.RecoveryCaseEntity
import com.example.data.repository.SampleAiRepository
import com.example.data.util.CyberUrlAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecoveryIntelligenceTest {

    @Test
    fun officialInstagramDomainIsSafe() {
        val result = CyberUrlAnalyzer.analyze("https://help.instagram.com/")
        assertEquals("OFFICIAL", result.verdict)
        assertEquals("instagram", result.matchedPlatformId)
        assertTrue(result.riskScore <= 10)
    }

    @Test
    fun fakePhishingDomainIsFlaggedDangerous() {
        val result = CyberUrlAnalyzer.analyze("http://insta-unlock-appeal.xyz/verify-login")
        assertEquals("DANGEROUS", result.verdict)
        assertTrue(result.riskScore >= 55)
    }

    @Test
    fun atSymbolMaskingAttackIsDangerous() {
        val result = CyberUrlAnalyzer.analyze("https://instagram.com@evil-site.top/login")
        assertEquals("DANGEROUS", result.verdict)
        assertTrue(result.riskScore >= 55)
    }

    @Test
    fun shortenerUrlIsFlaggedSuspicious() {
        val result = CyberUrlAnalyzer.analyze("https://bit.ly/recover-account")
        assertTrue(result.verdict == "SUSPICIOUS" || result.verdict == "DANGEROUS")
    }

    @Test
    fun caseAssessmentComputesScoreAndMissingItems() {
        val repo = SampleAiRepository()
        val partialCase = RecoveryCaseEntity(
            id = 1L,
            caseCode = "RX-IN-1024",
            platformId = "instagram",
            accountHandle = "@demo_user",
            issueType = "disabled",
            status = "diagnosing",
            summary = "Suspended without notice",
            hasRegisteredEmail = true,
            hasPhoneAccess = false,
            hasGovernmentIdReady = false,
            hasTwoFactorBackup = false,
            hasRejectionNotice = true,
            rejectionText = "",
            submittedAtMillis = 0L,
            reminderAtMillis = 0L,
            completenessScore = 0,
            lastUpdatedMillis = 0L
        )
        val assessment = repo.assessCase(partialCase)
        assertEquals(50, assessment.completenessScore)
        assertTrue(assessment.needsRejectionAnalysis)
        assertTrue(assessment.missingInfoAr.isNotEmpty())
    }
}
