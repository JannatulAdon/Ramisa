package com.example

import com.example.core.ai.RamisaSafetyEngine
import com.example.domain.model.AudioInputSource
import com.example.domain.model.GeoLocation
import com.example.domain.model.TriggerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RamisaSafetyEngineUnitTest {

  @Test
  fun engineNeverControlsOrDelaysSos() {
    assertFalse(RamisaSafetyEngine.CAN_AUTONOMOUSLY_TRIGGER_SOS)
    assertFalse(RamisaSafetyEngine.CAN_DELAY_SOS)
  }

  @Test
  fun acousticTriageAllowsPromptOnlyForLiveMicWhenGateTriggers() {
    val replay = RamisaSafetyEngine.evaluateAcousticSignal(
      screamScore = 0.95f,
      source = AudioInputSource.PRERECORDED_REPLAY,
      gateTriggered = true
    )
    assertTrue(replay.isCandidateAlert)
    assertFalse(replay.shouldOfferPrompt)

    val live = RamisaSafetyEngine.evaluateAcousticSignal(
      screamScore = 0.88f,
      source = AudioInputSource.LIVE_MICROPHONE,
      gateTriggered = true
    )
    assertTrue(live.isCandidateAlert)
    assertTrue(live.shouldOfferPrompt)
  }

  @Test
  fun cyberGuardDetectsAllFourThreatCategoriesInSingleWorkflow() {
    val assessment = RamisaSafetyEngine.analyzeCyberThreat(
      RamisaSafetyEngine.CyberThreatInput(
        suspiciousTextOrUrl = "https://bit.ly/verify-bkash Send OTP or I will leak your photo using this fake account and leak your home address",
        selectedSignals = setOf(
          RamisaSafetyEngine.CyberSignalFlag.SUSPICIOUS_LINK_OR_OTP,
          RamisaSafetyEngine.CyberSignalFlag.EXTORTION_OR_MEDIA_THREAT,
          RamisaSafetyEngine.CyberSignalFlag.FAKE_PROFILE_OR_IMPERSONATION,
          RamisaSafetyEngine.CyberSignalFlag.REPEATED_HARASSMENT_OR_DOXING
        )
      )
    )

    assertEquals(4, assessment.detectedCategories.size)
    assertTrue(assessment.detectedCategories.contains(RamisaSafetyEngine.CyberThreatCategory.PHISHING))
    assertTrue(assessment.detectedCategories.contains(RamisaSafetyEngine.CyberThreatCategory.BLACKMAIL_EXTORTION))
    assertTrue(assessment.detectedCategories.contains(RamisaSafetyEngine.CyberThreatCategory.IMPERSONATION))
    assertTrue(assessment.detectedCategories.contains(RamisaSafetyEngine.CyberThreatCategory.CYBERBULLYING_HARASSMENT))
    assertTrue(assessment.matchedIndicators.isNotEmpty())
    assertTrue(assessment.immediateActions.any { it.contains("Do NOT pay money", ignoreCase = true) })
    assertTrue(assessment.evidencePacketSummary.contains("RAMISA CYBER INCIDENT EVIDENCE PACKET"))
  }

  @Test
  fun incidentSummaryClassifiesTransitContextWithoutBlocking() {
    val summary = RamisaSafetyEngine.classifyAndSummarizeIncident(
      RamisaSafetyEngine.IncidentContextInput(
        triggerType = TriggerType.SOS_BUTTON,
        selectedSituation = RamisaSafetyEngine.IncidentSituation.UNSAFE_RIDE,
        userNote = "CNG driver changed route",
        location = GeoLocation(23.735, 90.395, "Shahbagh"),
        activeJourneySummary = "Mirpur 10 -> TSC"
      )
    )

    assertEquals(RamisaSafetyEngine.IncidentCategory.TRANSIT_INCIDENT, summary.category)
    assertTrue(summary.conciseSmsSummary.contains("Transit / Ride Safety"))
    assertTrue(summary.conciseSmsSummary.contains("Mirpur 10 -> TSC"))
    assertTrue(summary.detailedSummary.contains("does not delay or control SOS"))
  }
}
