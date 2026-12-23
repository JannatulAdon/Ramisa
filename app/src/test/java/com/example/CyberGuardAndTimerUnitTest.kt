package com.example

import com.example.core.ai.RamisaSafetyEngine
import com.example.features.cyber.CyberCrimeViewModel
import com.example.features.timer.SafetyTimerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CyberGuardAndTimerUnitTest {

  @Test
  fun cyberGuardViewModelRunsUnifiedWorkflowAndChecklist() {
    val vm = CyberCrimeViewModel()
    vm.toggleSignal(RamisaSafetyEngine.CyberSignalFlag.EXTORTION_OR_MEDIA_THREAT)
    vm.updateSuspiciousInput("Threatening to share edited photo unless I send bKash")
    vm.analyzeThreat()

    val assessment = vm.uiState.value.assessment
    assertNotNull(assessment)
    assertTrue(assessment!!.detectedCategories.contains(RamisaSafetyEngine.CyberThreatCategory.BLACKMAIL_EXTORTION))

    vm.toggleChecklistItem(0)
    assertEquals(setOf(0), vm.uiState.value.checkedChecklistIndices)
  }

  @Test
  fun safetyTimerDefaultsToNoAutoSmsOnExpiry() {
    val vm = SafetyTimerViewModel()
    assertFalse(vm.uiState.value.autoSendSmsOnExpiry)
    vm.setAutoSendSmsOnExpiry(true)
    assertTrue(vm.uiState.value.autoSendSmsOnExpiry)
  }
}
