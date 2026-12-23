package com.example.features.community

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.community.CommunityManager
import com.example.core.location.EmergencyLocationManager
import com.example.data.repository.AppSessionManager
import com.example.domain.model.AreaSafetyReport
import com.example.domain.model.CentralCommunityInfo
import com.example.domain.model.CentralCommunityPost
import com.example.domain.model.CommunityMember
import com.example.domain.model.CommunitySosAlert
import com.example.domain.model.CommunityTopicCategory
import com.example.domain.model.GeoLocation
import com.example.domain.model.HazardVerificationStatus
import com.example.domain.model.LiveShareSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import java.util.UUID

data class CommunityUiState(
  val selectedTab: Int = 0, // 0: Discussions & Messenger Forum, 1: Emergency SOS Feed, 2: Active Sisters & Advisors, 3: Safe Zones
  val selectedCategory: CommunityTopicCategory = CommunityTopicCategory.ALL,
  val searchQuery: String = "",
  val isOfflineMode: Boolean = false,
  
  // Post Creation Dialog
  val isCreatePostDialogVisible: Boolean = false,
  val newPostCategory: CommunityTopicCategory = CommunityTopicCategory.SISTERHOOD_GENERAL,
  val newPostTitle: String = "",
  val newPostContent: String = "",
  val newPostLocation: String = "Dhaka",
  val isNewPostAnonymous: Boolean = false,
  
  // Reply State
  val selectedPostForReply: CentralCommunityPost? = null,
  val replyInputText: String = "",
  val isReplyAnonymous: Boolean = false,

  // PIN Unlock
  val pinInput: String = "",
  val pinError: String? = null,
  val pinSuccessMessage: String? = null,

  // Safe Zones
  val areaReports: List<AreaSafetyReport> = emptyList(),
  val selectedSafeZoneFilter: String = "ALL",
  val isReportingDialogVisible: Boolean = false,
  val isPublishingHelp: Boolean = false,

  val testSosSuccessMessage: String? = null
)

class CommunityViewModel(application: Application) : AndroidViewModel(application) {

  private val _uiState = MutableStateFlow(CommunityUiState())
  val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

  val communityInfo: StateFlow<CentralCommunityInfo> = CommunityManager.communityInfo
  val communityPosts: StateFlow<List<CentralCommunityPost>> = CommunityManager.communityPosts
  val activeSosAlerts: StateFlow<List<CommunitySosAlert>> = CommunityManager.activeSosAlerts
  val communityMembers: StateFlow<List<CommunityMember>> = CommunityManager.communityMembers

  // Backward compatibility properties
  val communities = CommunityManager.communities
  val communityMessages = CommunityManager.communityMessages

  init {
    loadDefaultAreaReports()
    viewModelScope.launch { CommunityManager.refreshPosts() }
  }

  fun setSelectedTab(index: Int) {
    _uiState.update { it.copy(selectedTab = index) }
  }

  fun setSelectedCategory(category: CommunityTopicCategory) {
    _uiState.update { it.copy(selectedCategory = category) }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun toggleOfflineMode() {
    _uiState.update { it.copy(isOfflineMode = !it.isOfflineMode) }
  }

  // --- Create Post Dialog Management ---
  fun showCreatePostDialog(show: Boolean) {
    _uiState.update {
      it.copy(
        isCreatePostDialogVisible = show,
        newPostTitle = "",
        newPostContent = "",
        newPostLocation = "Dhaka",
        isNewPostAnonymous = false
      )
    }
  }

  fun updateNewPostCategory(category: CommunityTopicCategory) {
    _uiState.update { it.copy(newPostCategory = category) }
  }

  fun updateNewPostTitle(title: String) {
    _uiState.update { it.copy(newPostTitle = title) }
  }

  fun updateNewPostContent(content: String) {
    _uiState.update { it.copy(newPostContent = content) }
  }

  fun updateNewPostLocation(loc: String) {
    _uiState.update { it.copy(newPostLocation = loc) }
  }

  fun toggleNewPostAnonymous(anonymous: Boolean) {
    _uiState.update { it.copy(isNewPostAnonymous = anonymous) }
  }

  fun submitNewPost() {
    val title = _uiState.value.newPostTitle.trim()
    val content = _uiState.value.newPostContent.trim()
    if (title.isBlank() || content.isBlank()) return

    val draft = _uiState.value
    _uiState.update { it.copy(isCreatePostDialogVisible = false) }
    viewModelScope.launch {
      val published = CommunityManager.createPost(
        category = draft.newPostCategory,
        title = title,
        content = content,
        locationTag = draft.newPostLocation,
        isAnonymous = draft.isNewPostAnonymous,
        isOffline = draft.isOfflineMode
      )
      _uiState.update { it.copy(testSosSuccessMessage = if (published) "Post published to the community."
        else "Post is visible in this session only. Sign in and connect to publish.") }
    }
  }

  // --- Reactions ---
  fun toggleSupport(postId: String) {
    CommunityManager.toggleSupportReaction(postId)
  }

  fun toggleHelpful(postId: String) {
    CommunityManager.toggleHelpfulReaction(postId)
  }

  // --- Reply Management ---
  fun openReplyDialog(post: CentralCommunityPost) {
    _uiState.update {
      it.copy(
        selectedPostForReply = post,
        replyInputText = "",
        isReplyAnonymous = false
      )
    }
  }

  fun closeReplyDialog() {
    _uiState.update { it.copy(selectedPostForReply = null, replyInputText = "") }
  }

  fun updateReplyInput(text: String) {
    _uiState.update { it.copy(replyInputText = text) }
  }

  fun toggleReplyAnonymous(anonymous: Boolean) {
    _uiState.update { it.copy(isReplyAnonymous = anonymous) }
  }

  fun submitReply() {
    val post = _uiState.value.selectedPostForReply ?: return
    val text = _uiState.value.replyInputText.trim()
    if (text.isBlank()) return

    CommunityManager.addReply(
      postId = post.id,
      content = text,
      isAnonymous = _uiState.value.isReplyAnonymous
    )

    _uiState.update { it.copy(selectedPostForReply = null, replyInputText = "") }
  }

  // --- SOS Management ---
  fun previewCommunitySos() {
    CommunityManager.previewSos()
    _uiState.update { it.copy(testSosSuccessMessage = "Community SOS preview. No alert was sent.") }
  }

  fun postCommunityHelpRequest() {
    if (_uiState.value.isPublishingHelp) return
    _uiState.update { it.copy(isPublishingHelp = true) }
    viewModelScope.launch {
      val posted = CommunityManager.publishHelpRequest()
      _uiState.update { it.copy(isPublishingHelp = false, testSosSuccessMessage = if (posted)
        "Help request posted. Use SOS or 999 for immediate help."
        else "Could not post the help request. Check sign-in and your connection.") }
    }
  }

  fun respondToSosAlert(alertId: String) {
    val currentUserName = AppSessionManager.currentUser.value?.name ?: "RAMISA User"
    CommunityManager.respondToAlert(alertId, "$currentUserName (You)")
  }

  fun resolveSosAlert(alertId: String) {
    CommunityManager.resolveAlert(alertId)
  }

  fun clearTestSosMessage() {
    _uiState.update { it.copy(testSosSuccessMessage = null) }
  }

  // --- PIN unlock ---
  fun updatePinInput(pin: String) {
    _uiState.update { it.copy(pinInput = pin, pinError = null, pinSuccessMessage = null) }
  }

  fun verifyPin() {
    val pin = _uiState.value.pinInput.trim()
    if (CommunityManager.verifyOrUnlockPin(pin)) {
      _uiState.update { it.copy(pinSuccessMessage = "Verified Central Sisterhood Member", pinError = null) }
    } else {
      _uiState.update { it.copy(pinError = "ভুল পিন নম্বর! (Try default 1234)") }
    }
  }

  // --- Time-limited Area Observations (no unverified safety scores) ---
  private fun loadDefaultAreaReports() {
    _uiState.update { it.copy(areaReports = emptyList()) }
  }

  fun setSafeZoneFilter(filter: String) {
    _uiState.update { it.copy(selectedSafeZoneFilter = filter) }
  }

  fun showReportingDialog(show: Boolean) {
    _uiState.update { it.copy(isReportingDialogVisible = show) }
  }

  fun submitCommunityReport(
    areaName: String,
    areaNameBn: String,
    lightingStatus: String,
    isCaution: Boolean,
    note: String,
    ttlHours: Int = 24
  ) {
    val now = System.currentTimeMillis()
    val newReport = AreaSafetyReport(
      id = "rep_${UUID.randomUUID().toString().take(6)}",
      areaName = areaName.ifBlank { "Reported Area" },
      areaNameBn = areaNameBn.ifBlank { areaName },
      district = "Dhaka",
      observationSummary = note.ifBlank { if (isCaution) "Caution reported by user" else "Lighting/activity observation" },
      lightingStatus = lightingStatus,
      verificationStatus = HazardVerificationStatus.UNVERIFIED_REPORT,
      confirmationsCount = 1,
      reportedAtMillis = now,
      expiresAtMillis = now + ttlHours.coerceIn(1, 72) * 3_600_000L,
      isCautionZone = isCaution,
      safetyTips = if (note.isNotBlank()) listOf(note) else emptyList(),
      safetyTipsBn = if (note.isNotBlank()) listOf(note) else emptyList()
    )
    _uiState.update { state ->
      val active = state.areaReports.filter { it.isActive(now) }
      state.copy(
        areaReports = listOf(newReport) + active,
        isReportingDialogVisible = false
      )
    }
  }

  fun confirmCommunityReport(reportId: String) {
    val now = System.currentTimeMillis()
    _uiState.update { state ->
      val updated = state.areaReports
        .filter { it.isActive(now) }
        .map { report ->
          if (report.id != reportId) report
          else {
            val nextCount = report.confirmationsCount + 1
            report.copy(
              confirmationsCount = nextCount,
              verificationStatus = if (nextCount >= 2) HazardVerificationStatus.COMMUNITY_CONFIRMED
                else HazardVerificationStatus.UNVERIFIED_REPORT
            )
          }
        }
      state.copy(areaReports = updated)
    }
  }

  // Backward compatibility
  fun joinCommunityWithPin() { verifyPin() }
  fun toggleCommunityJoin(communityId: String) {}
  fun showCreateGroupDialog(show: Boolean) { showCreatePostDialog(show) }
  fun updateNewGroupName(name: String) { updateNewPostTitle(name) }
  fun updateNewGroupNameBn(name: String) {}
  fun updateNewGroupArea(area: String) { updateNewPostLocation(area) }
  fun updateNewGroupPin(pin: String) {}
  fun updateNewGroupDesc(desc: String) { updateNewPostContent(desc) }
  fun createCommunity() { submitNewPost() }
  fun updateChatInput(text: String) { updateReplyInput(text) }
  fun sendCommunityChatMessage(communityId: String = "ramisa_central") { submitReply() }
  fun setFilter(filter: String) { setSafeZoneFilter(filter) }
}
