package com.example.domain.model

enum class HazardVerificationStatus(val labelEn: String, val labelBn: String) {
  UNVERIFIED_REPORT("Unverified · 1 report", "অযাচাইকৃত · ১টি রিপোর্ট"),
  COMMUNITY_CONFIRMED("Confirmed (2+ reports)", "নিশ্চিত (২+ রিপোর্ট)")
}

enum class HazardCategory(val labelEn: String, val labelBn: String) {
  POOR_LIGHTING("Poor lighting", "অন্ধকার / আলো কম"),
  HARASSMENT_REPORTED("Harassment reported", "হয়রানির রিপোর্ট"),
  ISOLATED_CORRIDOR("Isolated corridor", "নির্জন রাস্তা"),
  TRANSIT_HAZARD("Transit hazard", "যানবাহন / স্টপেজ ঝুঁকি")
}

/**
 * Time-limited community or device-local hazard report.
 * Replaces speculative danger zones and unverified risk scores.
 */
data class HazardReport(
  val id: String,
  val title: String,
  val areaName: String,
  val category: HazardCategory,
  val verificationStatus: HazardVerificationStatus,
  val latitude: Double,
  val longitude: Double,
  val observation: String,
  val reportedAtMillis: Long,
  val expiresAtMillis: Long,
  val confirmationsCount: Int = 1,
  val nearestPoliceContact: String = "",
  val isLocalDeviceReport: Boolean = true
) {
  fun isActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
    expiresAtMillis > nowMillis

  fun remainingHours(nowMillis: Long = System.currentTimeMillis()): Int {
    val diff = (expiresAtMillis - nowMillis).coerceAtLeast(0L)
    return ((diff + 3_599_999L) / 3_600_000L).toInt()
  }
}
