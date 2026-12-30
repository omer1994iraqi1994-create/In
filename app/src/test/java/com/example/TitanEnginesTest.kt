package com.example

import com.example.data.local.AppealEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.local.VaultFileEntity
import com.example.data.ml.OnDeviceVisionEngine
import com.example.data.util.QuantumFileEngine
import com.example.data.util.ScamMessageAnalyzer
import com.example.data.util.SocialExportAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TitanEnginesTest {

    @Test
    fun scamDetectorFlagsIraqiOtpAndUrgency() {
        val msg = "عاجل! حسابك راح ينحذف خلال 24 ساعة، دزلي الرمز الكود مال التحقق فوراً على https://insta-help.xyz/verify"
        val report = ScamMessageAnalyzer.analyze(msg)
        assertEquals("SCAM_ALERT", report.verdict)
        assertTrue("Expected high risk score, got ${report.riskScore}", report.riskScore >= 70)
        assertEquals(1, report.dangerousUrls.size)
    }

    @Test
    fun scamDetectorAllowsBenignMessage() {
        val msg = "Hello, we can meet at 5 PM tomorrow to review the project slides."
        val report = ScamMessageAnalyzer.analyze(msg)
        assertEquals("LOW_RISK", report.verdict)
        assertTrue(report.riskScore < 25)
        assertTrue(report.extractedUrls.isEmpty())
    }

    @Test
    fun fileEngineClassifiesAndDetectsDoubleExtensionMalware() {
        assertEquals("PHOTO", QuantumFileEngine.classifyFile("receipt.JPG", "image/jpeg"))
        assertEquals("BACKUP", QuantumFileEngine.classifyFile("chat_backup.zip", "application/zip"))
        assertEquals("DOCUMENT", QuantumFileEngine.classifyFile("appeal.pdf", "application/pdf"))

        val risk = QuantumFileEngine.evaluateRisk(
            name = "invoice.pdf.exe",
            mime = "application/octet-stream",
            sizeBytes = 42_000L,
            sha256 = "a".repeat(64)
        )
        assertEquals("HIGH", risk.riskLevel)
        assertTrue(risk.riskScore >= 65)
    }

    @Test
    fun fileEngineFindsExactSha256Duplicates() {
        val hashA = QuantumFileEngine.computeSha256(ByteArrayInputStream("titan-sample-data".toByteArray()))
        val hashB = QuantumFileEngine.computeSha256(ByteArrayInputStream("different-data".toByteArray()))
        assertEquals(64, hashA.length)

        val files = listOf(
            VaultFileEntity(1, "content://1", "a1.pdf", "application/pdf", "DOCUMENT", 1024L, 0L, hashA, "VERIFIED", "SAFE", false, 0L),
            VaultFileEntity(2, "content://2", "a2.pdf", "application/pdf", "DOCUMENT", 1024L, 0L, hashA, "VERIFIED", "SAFE", false, 0L),
            VaultFileEntity(3, "content://3", "b.pdf", "application/pdf", "DOCUMENT", 512L, 0L, hashB, "VERIFIED", "SAFE", false, 0L)
        )
        val dupes = QuantumFileEngine.findExactDuplicates(files)
        assertEquals(1, dupes.size)
        assertEquals(2, dupes.first().files.size)
        assertEquals(1024L, dupes.first().reclaimableBytes)
    }

    @Test
    fun vaultJsonBackupRoundTripPreservesCasesAndAppeals() {
        val cases = listOf(
            RecoveryCaseEntity(
                id = 1L,
                caseCode = "RX-TG-991",
                platformId = "telegram",
                accountHandle = "@titan_user",
                issueType = "hacked",
                status = "submitted",
                summary = "Lost access after phishing DM",
                hasRegisteredEmail = true,
                hasPhoneAccess = true,
                hasGovernmentIdReady = false,
                hasTwoFactorBackup = true,
                hasRejectionNotice = false,
                rejectionText = "",
                submittedAtMillis = 1000L,
                reminderAtMillis = 2000L,
                completenessScore = 75,
                lastUpdatedMillis = 1500L
            )
        )
        val appeals = listOf(
            AppealEntity(
                id = 1L,
                caseId = 1L,
                platformId = "telegram",
                issueType = "hacked",
                languageCode = "en",
                tone = "formal",
                subject = "Account Recovery Request",
                body = "Factual appeal statement.",
                truthConfirmed = true,
                createdAtMillis = 1200L
            )
        )

        val json = QuantumFileEngine.buildVaultBackupJson(cases, appeals, emptyList())
        val (restoredCases, restoredAppeals) = QuantumFileEngine.parseBackupCases(json)

        assertEquals(1, restoredCases.size)
        assertEquals("RX-TG-991", restoredCases.first().caseCode)
        assertEquals("@titan_user", restoredCases.first().accountHandle)
        assertEquals(75, restoredCases.first().completenessScore)

        assertEquals(1, restoredAppeals.size)
        assertEquals("Account Recovery Request", restoredAppeals.first().subject)
    }

    @Test
    fun socialExportAnalyzerParsesWhatsAppTxtAndJson() {
        val waExport = """
            12/01/2025, 10:00 - Ali: Hi check this link https://insta-verify-fake.xyz/login
            12/01/2025, 10:02 - Sara: Please don't share your OTP code!
            12/01/2025, 10:05 - Ali: Okay thanks!
        """.trimIndent()
        val waReport = SocialExportAnalyzer.analyzeTextExport("WhatsApp_Chat.txt", waExport)
        assertEquals(3, waReport.estimatedMessages)
        assertEquals("Ali", waReport.topSenders.first().first)
        assertEquals(1, waReport.suspiciousLinks.size)
        assertTrue(waReport.scamScore >= 40)

        val jsonExport = """
            {"messages":[
              {"sender_name":"UserA","content":"Hello team https://help.instagram.com/"},
              {"sender_name":"UserB","content":"Thanks for the official link"}
            ]}
        """.trimIndent()
        val jsonReport = SocialExportAnalyzer.analyzeTextExport("messages.json", jsonExport)
        assertEquals(2, jsonReport.estimatedMessages)
        assertEquals(1, jsonReport.totalLinks)
        assertTrue(jsonReport.suspiciousLinks.isEmpty())
    }

    @Test
    fun dHashSimilarityComputesExactHammingDistance() {
        val h1 = 0x0F0F0F0F0F0F0F0FL
        val h2 = 0x0F0F0F0F0F0F0F0EL // 1 bit difference
        assertEquals(1, OnDeviceVisionEngine.hammingDistance64(h1, h2))
        assertEquals(100, OnDeviceVisionEngine.similarityFromHex("0f0f0f0f0f0f0f0f", "0f0f0f0f0f0f0f0f"))
        assertEquals(0, OnDeviceVisionEngine.similarityFromHex("0000000000000000", "ffffffffffffffff"))
        assertTrue(OnDeviceVisionEngine.similarityFromHex("0f0f0f0f0f0f0f0f", "0f0f0f0f0f0f0f0e") >= 98)
    }
}
