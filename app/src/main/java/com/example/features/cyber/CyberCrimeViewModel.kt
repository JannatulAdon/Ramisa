package com.example.features.cyber

import androidx.lifecycle.ViewModel
import com.example.core.ai.RamisaSafetyEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CyberResource(
  val id: String,
  val organization: String,
  val organizationBengali: String,
  val category: String,
  val hotline: String,
  val email: String,
  val operatingHours: String,
  val guideSteps: List<String>
)

data class CyberCrimeUiState(
  val resources: List<CyberResource> = emptyList(),
  val suspiciousInput: String = "",
  val incidentNotes: String = "",
  val selectedSignals: Set<RamisaSafetyEngine.CyberSignalFlag> = emptySet(),
  val assessment: RamisaSafetyEngine.CyberThreatAssessment? = null,
  val checkedChecklistIndices: Set<Int> = emptySet(),
  val feedbackMessage: String? = null
)

class CyberCrimeViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(CyberCrimeUiState())
  val uiState: StateFlow<CyberCrimeUiState> = _uiState.asStateFlow()

  init {
    loadCyberResources()
  }

  private fun loadCyberResources() {
    _uiState.update {
      it.copy(
        resources = listOf(
          CyberResource(
            id = "res_police_cyber",
            organization = "Police Cyber Support for Women (PCSW)",
            organizationBengali = "পুলিশ সাইবার সাপোর্ট ফর উইমেন",
            category = "Dedicated Women Cyber Desk",
            hotline = "01320000888",
            email = "cybersupport.women@police.gov.bd",
            operatingHours = "24/7 National Operations",
            guideSteps = listOf(
              "1. Take unedited full screenshots including URL, timestamps, and sender profile ID.",
              "2. Do NOT delete threatening chats or block the profile before preserving URLs.",
              "3. Send digital evidence to cybersupport.women@police.gov.bd or call 01320000888."
            )
          ),
          CyberResource(
            id = "res_cid_cyber",
            organization = "CID Cyber Police Centre (CPC)",
            organizationBengali = "সিআইডি সাইবার পুলিশ সেন্টার",
            category = "Blackmail, Impersonation & Doxing",
            hotline = "01769691522",
            email = "cpc.cid@police.gov.bd",
            operatingHours = "24/7 Emergency Line",
            guideSteps = listOf(
              "1. Preserves evidence for blackmailed media, fake profiles, and doxing threats.",
              "2. Coordinates with BTRC and platforms for takedown of unauthorized content."
            )
          ),
          CyberResource(
            id = "res_btrc_takedown",
            organization = "BTRC Cyber Takedown Cell",
            organizationBengali = "বিটিআরসি সাইবার সেল (১০০)",
            category = "Phishing Links & Content Blocking",
            hotline = "100",
            email = "btrc@btrc.gov.bd",
            operatingHours = "Direct Telecom Regulatory Reporting",
            guideSteps = listOf(
              "1. Report fraudulent phishing domains or unlawful links for blocking in Bangladesh.",
              "2. Dial 100 to report active scam/harassment URLs."
            )
          )
        )
      )
    }
  }

  fun updateSuspiciousInput(input: String) {
    _uiState.update { it.copy(suspiciousInput = input) }
  }

  fun updateIncidentNotes(notes: String) {
    _uiState.update { it.copy(incidentNotes = notes) }
  }

  fun toggleSignal(flag: RamisaSafetyEngine.CyberSignalFlag) {
    _uiState.update { state ->
      val next = if (flag in state.selectedSignals) state.selectedSignals - flag
        else state.selectedSignals + flag
      state.copy(selectedSignals = next)
    }
  }

  fun analyzeThreat() {
    val state = _uiState.value
    val assessment = RamisaSafetyEngine.analyzeCyberThreat(
      RamisaSafetyEngine.CyberThreatInput(
        suspiciousTextOrUrl = state.suspiciousInput,
        incidentNotes = state.incidentNotes,
        selectedSignals = state.selectedSignals
      )
    )
    _uiState.update {
      it.copy(
        assessment = assessment,
        feedbackMessage = "Unified CyberGuard analysis complete. Follow the action plan and preserve evidence before blocking."
      )
    }
  }

  fun toggleChecklistItem(index: Int) {
    _uiState.update { state ->
      val next = if (index in state.checkedChecklistIndices) state.checkedChecklistIndices - index
        else state.checkedChecklistIndices + index
      state.copy(checkedChecklistIndices = next)
    }
  }

  fun clearFeedback() {
    _uiState.update { it.copy(feedbackMessage = null) }
  }
}
