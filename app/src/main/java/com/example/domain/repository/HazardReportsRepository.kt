package com.example.domain.repository

import com.example.domain.model.HazardCategory
import com.example.domain.model.HazardReport
import com.example.domain.model.HazardVerificationStatus
import kotlinx.coroutines.flow.StateFlow

interface HazardReportsRepository {
  val hazardReports: StateFlow<List<HazardReport>>

  suspend fun getActiveHazardReports(nowMillis: Long = System.currentTimeMillis()): List<HazardReport>

  suspend fun searchHazardReports(
    query: String,
    verificationFilter: HazardVerificationStatus? = null,
    categoryFilter: HazardCategory? = null,
    nowMillis: Long = System.currentTimeMillis()
  ): List<HazardReport>

  suspend fun submitHazardReport(
    title: String,
    areaName: String,
    observation: String,
    category: HazardCategory,
    ttlHours: Int,
    lat: Double,
    lng: Double,
    nowMillis: Long = System.currentTimeMillis()
  ): Boolean

  suspend fun confirmHazardReport(
    reportId: String,
    nowMillis: Long = System.currentTimeMillis()
  ): Boolean

  suspend fun resolveHazardReport(reportId: String): Boolean
}
