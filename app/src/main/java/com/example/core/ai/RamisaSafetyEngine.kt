package com.example.core.ai

import com.example.domain.model.AudioInputSource
import com.example.domain.model.GeoLocation
import com.example.domain.model.TriggerType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Centralized, deterministic on-device intelligence coordinator for RAMISA.
 *
 * Replaces fragmented AI/scoring concepts with one transparent module covering:
 * 1. Acoustic event triage (paired with on-device YAMNet + AcousticAlertGate)
 * 2. Unified CyberGuard threat analysis (phishing, blackmail, impersonation, cyberbullying)
 * 3. Non-blocking incident classification and SOS summary preparation
 *
 * Invariant: this engine never delays, suppresses, or autonomously dispatches SOS.
 */
object RamisaSafetyEngine {

  const val CAN_AUTONOMOUSLY_TRIGGER_SOS = false
  const val CAN_DELAY_SOS = false

  // ---------------------------------------------------------------------------
  // 1. Acoustic Signal Triage (Specific, Testable Event)
  // ---------------------------------------------------------------------------

  data class AcousticTriageResult(
    val isCandidateAlert: Boolean,
    val shouldOfferPrompt: Boolean,
    val label: String,
    val explanation: String,
    val methodology: String
  )

  fun evaluateAcousticSignal(
    screamScore: Float?,
    source: AudioInputSource,
    gateTriggered: Boolean,
    scoreThreshold: Float = 0.65f
  ): AcousticTriageResult {
    val score = screamScore?.takeIf { it.isFinite() } ?: 0f
    val candidate = score >= scoreThreshold
    val promptAllowed = source == AudioInputSource.LIVE_MICROPHONE && gateTriggered
    val label = when {
      source == AudioInputSource.NONE -> "No audio sample analysed"
      source == AudioInputSource.MANUAL_PREVIEW -> "Manual confirmation preview"
      source == AudioInputSource.PRERECORDED_REPLAY -> "Bundled speech replay (alerts disabled)"
      promptAllowed -> "Repeated scream-like audio pattern"
      candidate -> "Single high screaming-class window"
      else -> "No repeated scream pattern observed"
    }
    val explanation = when {
      source == AudioInputSource.MANUAL_PREVIEW ->
        "Interface preview only. No audio was analysed and no alert can be sent."
      source == AudioInputSource.PRERECORDED_REPLAY ->
        "Executed on bundled test audio. Live SOS prompts are blocked for replay inputs."
      promptAllowed ->
        "Two successive live 0.975s windows crossed the $scoreThreshold Screaming class threshold. Confirm only if you need SOS."
      candidate ->
        "One window crossed $scoreThreshold; waiting for confirmation window before offering an opt-in prompt."
      else ->
        "Sound categories do not establish safety or danger. Manual SOS remains immediately available."
    }
    return AcousticTriageResult(
      isCandidateAlert = candidate,
      shouldOfferPrompt = promptAllowed,
      label = label,
      explanation = explanation,
      methodology = "On-device YAMNet Screaming class gate (threshold=$scoreThreshold, consecutive windows=2, live mic only)."
    )
  }

  // ---------------------------------------------------------------------------
  // 2. Unified CyberGuard Threat Analysis
  // ---------------------------------------------------------------------------

  enum class CyberThreatCategory(
    val titleEn: String,
    val titleBn: String,
    val priorityDesk: String
  ) {
    PHISHING("Phishing & Credential Theft", "ফিশিং ও তথ্য চুরি", "BTRC (100) & Bank/MFS Fraud Desk"),
    BLACKMAIL_EXTORTION("Blackmail & Sextortion", "ব্ল্যাকমেইল ও ভয়ভীতি", "Police Cyber Support for Women (01320000888)"),
    IMPERSONATION("Impersonation & Fake Profile", "ফেক আইডি ও ছদ্মবেশ", "Police Cyber Support for Women (01320000888)"),
    CYBERBULLYING_HARASSMENT("Cyberbullying & Doxing", "সাইবার হয়রানি ও ডক্সিং", "CID Cyber Police Centre (01769691522)")
  }

  enum class CyberSignalFlag(val labelEn: String, val labelBn: String) {
    SUSPICIOUS_LINK_OR_OTP("Suspicious link, OTP, PIN, or MFS request", "সন্দেহজনক লিংক, ওটিপি বা পিন চাওয়া"),
    EXTORTION_OR_MEDIA_THREAT("Threat to leak photos/videos or demand money", "ছবি/ভিডিও ফাঁসের হুমকি বা টাকা দাবি"),
    FAKE_PROFILE_OR_IMPERSONATION("Fake account using your name or photos", "আপনার নাম বা ছবি ব্যবহার করে ফেক আইডি"),
    REPEATED_HARASSMENT_OR_DOXING("Repeated threats, stalking, or personal info leak", "ধারাবাহিক হুমকি বা ব্যক্তিগত তথ্য প্রকাশ")
  }

  data class CyberThreatInput(
    val suspiciousTextOrUrl: String,
    val incidentNotes: String = "",
    val selectedSignals: Set<CyberSignalFlag> = emptySet(),
    val timestampMillis: Long = System.currentTimeMillis()
  )

  data class CyberThreatAssessment(
    val detectedCategories: List<CyberThreatCategory>,
    val matchedIndicators: List<String>,
    val immediateActions: List<String>,
    val preservationChecklist: List<String>,
    val recommendedContacts: List<String>,
    val evidencePacketSummary: String,
    val transparentMethodology: String
  )

  fun analyzeCyberThreat(input: CyberThreatInput): CyberThreatAssessment {
    val combined = "${input.suspiciousTextOrUrl} ${input.incidentNotes}".lowercase(Locale.US)
    val categories = linkedSetOf<CyberThreatCategory>()
    val indicators = mutableListOf<String>()

    val phishingKeywords = listOf("http://", "https://", "bit.ly", "tinyurl", "otp", "pin", "password", "verify", "suspended", "bkash", "nagad", "rocket", "login", "winner", "prize")
    val blackmailKeywords = listOf("leak", "nude", "video", "photo", "viral", "pay", "money", "taka", "blackmail", "extort", "expose", "send tk", "ব্ল্যাকমেইল", "ভাইরাল", "টাকা")
    val impersonationKeywords = listOf("fake id", "fake account", "impersonat", "clone", "pretending", "my photo", "my name", "profile link", "ফেক আইডি", "ভুয়া অ্যাকাউন্ট")
    val harassmentKeywords = listOf("kill", "rape", "acid", "follow", "address", "phone number", "dox", "harass", "stalk", "slur", "threat", "হুমকি", "হয়রানি")

    if (CyberSignalFlag.SUSPICIOUS_LINK_OR_OTP in input.selectedSignals) {
      categories += CyberThreatCategory.PHISHING
      indicators += "Flagged suspicious link, OTP, PIN, or MFS credential request"
    }
    val hitPhish = phishingKeywords.filter { combined.contains(it) }
    if (hitPhish.isNotEmpty()) {
      categories += CyberThreatCategory.PHISHING
      indicators += "Text matched phishing/credential keywords: ${hitPhish.take(4).joinToString(", ")}"
    }

    if (CyberSignalFlag.EXTORTION_OR_MEDIA_THREAT in input.selectedSignals) {
      categories += CyberThreatCategory.BLACKMAIL_EXTORTION
      indicators += "Flagged extortion or private media leak threat"
    }
    val hitBlackmail = blackmailKeywords.filter { combined.contains(it) }
    if (hitBlackmail.isNotEmpty()) {
      categories += CyberThreatCategory.BLACKMAIL_EXTORTION
      indicators += "Text matched extortion/blackmail indicators: ${hitBlackmail.take(4).joinToString(", ")}"
    }

    if (CyberSignalFlag.FAKE_PROFILE_OR_IMPERSONATION in input.selectedSignals) {
      categories += CyberThreatCategory.IMPERSONATION
      indicators += "Flagged fake profile or identity misuse"
    }
    val hitImpersonation = impersonationKeywords.filter { combined.contains(it) }
    if (hitImpersonation.isNotEmpty()) {
      categories += CyberThreatCategory.IMPERSONATION
      indicators += "Text matched impersonation indicators: ${hitImpersonation.take(4).joinToString(", ")}"
    }

    if (CyberSignalFlag.REPEATED_HARASSMENT_OR_DOXING in input.selectedSignals) {
      categories += CyberThreatCategory.CYBERBULLYING_HARASSMENT
      indicators += "Flagged repeated harassment, stalking, or doxing"
    }
    val hitHarassment = harassmentKeywords.filter { combined.contains(it) }
    if (hitHarassment.isNotEmpty()) {
      categories += CyberThreatCategory.CYBERBULLYING_HARASSMENT
      indicators += "Text matched harassment/doxing indicators: ${hitHarassment.take(4).joinToString(", ")}"
    }

    val actions = linkedSetOf<String>()
    val contacts = linkedSetOf<String>()

    if (CyberThreatCategory.BLACKMAIL_EXTORTION in categories) {
      actions += "Do NOT pay money or send more photos/videos; extortion demands escalate after payment."
      actions += "Do NOT delete chats yet — capture unedited screenshots with dates, handles, and payment numbers."
      contacts += "Police Cyber Support for Women (PCSW): 01320000888 / cybersupport.women@police.gov.bd"
      contacts += "CID Cyber Police Centre: 01769691522 (media takedown & extortion)"
    }
    if (CyberThreatCategory.PHISHING in categories) {
      actions += "Do NOT open suspicious links or share OTPs/PINs (bKash, Nagad, email, or social accounts)."
      actions += "If you entered credentials, immediately change passwords, revoke active sessions, and turn on 2FA."
      contacts += "BTRC Cyber Takedown Cell: 100 (malicious link reporting)"
    }
    if (CyberThreatCategory.IMPERSONATION in categories) {
      actions += "Copy the exact profile URL/ID of the impersonating account before reporting or blocking."
      actions += "Report the fake account in-platform as impersonation and alert close contacts not to respond."
      contacts += "Police Cyber Support for Women (PCSW): 01320000888"
    }
    if (CyberThreatCategory.CYBERBULLYING_HARASSMENT in categories) {
      actions += "Mute/restrict the sender after capturing URLs and timestamps; lock down privacy settings."
      actions += "If physical threats or home/work addresses are shared, notify trusted contacts and call 999 or file a Thana GD."
      contacts += "National Emergency: 999 (if physical threat is imminent)"
      contacts += "CID Cyber Police Centre: 01769691522"
    }
    if (categories.isEmpty()) {
      actions += "Select any observed signals or paste suspicious messages/URLs above to see tailored actions."
      actions += "Capture full screenshots with visible URLs and timestamps before blocking any account."
      contacts += "Police Cyber Support for Women (PCSW): 01320000888"
    }

    val checklist = listOf(
      "Full unedited screenshots showing sender profile name and timestamps",
      "Exact account URL / numeric ID or offending link saved in text",
      "Any phone/MFS account numbers used in threats or scams",
      "Original conversation kept intact until reviewed by Cyber Support"
    )

    val formattedTime = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(input.timestampMillis))
    val categorySummary = if (categories.isEmpty()) "Unclassified digital safety concern"
      else categories.joinToString(" + ") { it.titleEn }

    val packet = buildString {
      appendLine("RAMISA CYBER INCIDENT EVIDENCE PACKET")
      appendLine("Timestamp: $formattedTime")
      appendLine("Classification: $categorySummary")
      if (indicators.isNotEmpty()) {
        appendLine("Matched Signals:")
        indicators.forEach { appendLine("- $it") }
      }
      if (input.suspiciousTextOrUrl.isNotBlank()) {
        appendLine("Submitted Message / URL:")
        appendLine(input.suspiciousTextOrUrl.trim())
      }
      if (input.incidentNotes.isNotBlank()) {
        appendLine("Additional Notes:")
        appendLine(input.incidentNotes.trim())
      }
      appendLine("Recommended Contacts:")
      contacts.forEach { appendLine("- $it") }
    }.trimEnd()

    return CyberThreatAssessment(
      detectedCategories = categories.toList(),
      matchedIndicators = indicators,
      immediateActions = actions.toList(),
      preservationChecklist = checklist,
      recommendedContacts = contacts.toList(),
      evidencePacketSummary = packet,
      transparentMethodology = "Deterministic keyword and user-signal checklist across phishing, extortion, impersonation, and harassment. No unverified risk score is computed."
    )
  }

  // ---------------------------------------------------------------------------
  // 3. Non-Blocking Incident Classification & SOS Summary Assistant
  // ---------------------------------------------------------------------------

  enum class IncidentSituation(val labelEn: String, val labelBn: String) {
    UNSAFE_RIDE("Unsafe ride / transit", "অনিরাপদ যাত্রা / যানবাহন"),
    BEING_FOLLOWED("Being followed / stalked", "পিছু নেওয়া / অনুসরণ"),
    HARASSMENT_OR_ASSAULT("Harassment or threat", "হয়রানি বা হুমকি"),
    MEDICAL_EMERGENCY("Medical / injury aid", "চিকিৎসা বা আঘাত"),
    CHECKIN_MISSED("Missed safety check-in", "চেক-ইন মিস হয়েছে"),
    CYBER_EXTORTION("Cyber blackmail / threat", "সাইবার ব্ল্যাকমেইল / হুমকি")
  }

  enum class IncidentCategory(val labelEn: String, val labelBn: String) {
    TRANSIT_INCIDENT("Transit / Ride Safety", "যাত্রা ও পরিবহন"),
    STREET_SAFETY_THREAT("Street Safety / Harassment", "রাস্তায় নিরাপত্তা / হয়রানি"),
    CHECKIN_TIMEOUT("Check-in / Overdue Trip", "চেক-ইন সময়সীমা"),
    ACOUSTIC_DISTRESS("Acoustic Distress Review", "শব্দ-ভিত্তিক সতর্কতা"),
    MEDICAL_ASSISTANCE("Medical / First Aid", "প্রাথমিক চিকিৎসা"),
    CYBER_ESCALATION("Cyber Threat Escalation", "সাইবার হুমকি"),
    GENERAL_SOS("Manual SOS Assistance", "জরুরি SOS সহায়তা")
  }

  data class IncidentContextInput(
    val triggerType: TriggerType = TriggerType.SOS_BUTTON,
    val selectedSituation: IncidentSituation? = null,
    val userNote: String = "",
    val location: GeoLocation? = null,
    val activeJourneySummary: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
  )

  data class IncidentSummaryResult(
    val category: IncidentCategory,
    val categoryLabel: String,
    val conciseSmsSummary: String,
    val detailedSummary: String,
    val suggestedGuidanceIds: List<String>,
    val transparentBasis: String
  )

  fun classifyAndSummarizeIncident(input: IncidentContextInput): IncidentSummaryResult {
    val noteLower = input.userNote.lowercase(Locale.US)

    val (category, basis) = when {
      input.selectedSituation == IncidentSituation.UNSAFE_RIDE ||
        noteLower.containsAny("rickshaw", "cng", "bus", "uber", "pathao", "driver", "plate", "রিকশা", "সিএনজি") ->
        IncidentCategory.TRANSIT_INCIDENT to "Situation tag or transit keywords matched"

      input.selectedSituation == IncidentSituation.MEDICAL_EMERGENCY ||
        noteLower.containsAny("bleed", "burn", "faint", "injured", "pepper", "ambulance", "আঘাত", "রক্ত") ->
        IncidentCategory.MEDICAL_ASSISTANCE to "Situation tag or medical keywords matched"

      input.selectedSituation == IncidentSituation.CYBER_EXTORTION ||
        noteLower.containsAny("blackmail", "phishing", "leak", "cyber", "ব্ল্যাকমেইল") ->
        IncidentCategory.CYBER_ESCALATION to "Situation tag or cyber threat keywords matched"

      input.selectedSituation == IncidentSituation.CHECKIN_MISSED ||
        input.triggerType == TriggerType.SAFETY_CHECK_TIMEOUT ||
        input.triggerType == TriggerType.JOURNEY_DEVIATION ->
        IncidentCategory.CHECKIN_TIMEOUT to "Trigger type (${input.triggerType.name}) or missed check-in tag"

      input.selectedSituation == IncidentSituation.BEING_FOLLOWED ||
        input.selectedSituation == IncidentSituation.HARASSMENT_OR_ASSAULT ||
        noteLower.containsAny("follow", "stalk", "harass", "threat", "পিছু", "হুমকি") ->
        IncidentCategory.STREET_SAFETY_THREAT to "Situation tag or street-safety keywords matched"

      noteLower.containsAny("scream", "yamnet", "acoustic") ->
        IncidentCategory.ACOUSTIC_DISTRESS to "Acoustic review context"

      else ->
        IncidentCategory.GENERAL_SOS to "Manual SOS trigger (${input.triggerType.name})"
    }

    val locText = input.location?.takeIf { it.isAvailable }?.let {
      "${it.addressName} (${String.format(Locale.US, "%.5f,%.5f", it.latitude, it.longitude)})"
    } ?: "Location unavailable"

    val conciseSms = buildString {
      append("[${category.labelEn}]")
      input.activeJourneySummary?.takeIf { it.isNotBlank() }?.let { append(" Trip: $it.") }
      input.userNote.trim().takeIf { it.isNotBlank() }?.let { append(" Note: ${it.take(90)}") }
    }.trim()

    val formattedTime = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(input.timestampMillis))
    val detailed = buildString {
      appendLine("Incident Type: ${category.labelEn} (${category.labelBn})")
      appendLine("Time: $formattedTime")
      appendLine("Trigger: ${input.triggerType.name}")
      appendLine("Location: $locText")
      input.activeJourneySummary?.takeIf { it.isNotBlank() }?.let { appendLine("Active Trip: $it") }
      input.userNote.trim().takeIf { it.isNotBlank() }?.let { appendLine("User Note: $it") }
      appendLine("Classification Basis: $basis")
      append("Advisory Note: Helper summary only — does not delay or control SOS dispatch.")
    }

    val guidanceIds = when (category) {
      IncidentCategory.TRANSIT_INCIDENT -> listOf("tip_1", "tip_4")
      IncidentCategory.STREET_SAFETY_THREAT -> listOf("tip_4", "tip_2")
      IncidentCategory.MEDICAL_ASSISTANCE -> listOf("tip_5")
      IncidentCategory.CYBER_ESCALATION -> listOf("tip_3")
      else -> listOf("tip_2", "tip_4")
    }

    return IncidentSummaryResult(
      category = category,
      categoryLabel = category.labelEn,
      conciseSmsSummary = conciseSms,
      detailedSummary = detailed,
      suggestedGuidanceIds = guidanceIds,
      transparentBasis = basis
    )
  }

  private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }
}
