package com.example.domain.model

enum class TipCategory {
  TRANSIT,
  STREET_SAFETY,
  LEGAL_RIGHTS,
  CYBER_SAFETY,
  FIRST_AID
}

data class SafetyTip(
  val id: String,
  val titleEn: String,
  val titleBn: String,
  val summaryEn: String,
  val summaryBn: String,
  val detailsEn: String,
  val detailsBn: String,
  val category: TipCategory,
  val legalActRef: String? = null,
  val sourceOrganization: String = "Bangladesh National Safety Directory",
  val sourceReferenceUrl: String = "https://www.police.gov.bd/en/hot_line_number",
  val lastReviewed: String = "Reviewed 2026-11"
)
