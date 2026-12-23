package com.example.data.repository

import com.example.core.utils.BangladeshHotlines
import com.example.domain.model.SafetyTip
import com.example.domain.model.TipCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Static, reviewed safety and legal reference guidance from named institutional sources.
 * Never generates unrestricted or unverified AI instructions.
 */
class SafetyGuideRepository {

  private val tips = listOf(
    SafetyTip(
      id = "tip_1",
      titleEn = "Rickshaw & CNG Safety in Dhaka",
      titleBn = "রিকশা ও সিএনজি চলাচলে সতর্কতা",
      summaryEn = "Note the Metro registration plate and share trip details before boarding.",
      summaryBn = "সিএনজি বা রিকশায় ওঠার আগে নম্বর প্লেট দেখে নিন এবং যাত্রার তথ্য শেয়ার করুন।",
      detailsEn = "Before boarding a CNG or Rickshaw, note the Metro registration plate (e.g. ঢাকা মেট্রো-থ ১১-২২৩৩). Sit away from open side grills and share your trip details with a trusted contact.",
      detailsBn = "সিএনজি বা রিকশায় উঠার সময় ঢাকা মেট্রোর নাম্বার প্লেট লক্ষ্য করুন। ব্যাগ সবসময় ভেতরের দিকে রাখুন এবং বিশ্বস্ত কাউকে যাত্রার তথ্য শেয়ার করে রাখুন।",
      category = TipCategory.TRANSIT,
      sourceOrganization = "Bangladesh Police / DMP Public Commuter Advisory",
      sourceReferenceUrl = "https://www.police.gov.bd/en/hot_line_number",
      lastReviewed = "Reviewed 2026-11"
    ),
    SafetyTip(
      id = "tip_2",
      titleEn = "Women & Child Repression Prevention Act 2000",
      titleBn = "নারী ও শিশু নির্যাতন দমন আইন ২০০০",
      summaryEn = "Know your legal protections and toll-free legal assistance (16699).",
      summaryBn = "বাংলাদেশ আইনের অধীনে আপনার আইনি সুরক্ষা ও টোল-ফ্রি আইনি সহায়তা (১৬৬৯৯) জানুন।",
      detailsEn = "The Women and Children Repression Prevention Act sets out protections against specific forms of violence and abuse. Call ${BangladeshHotlines.LEGAL_AID} toll-free to ask the Legal Aid Department about legal assistance and filing an FIR/GD.",
      detailsBn = "নারী ও শিশু নির্যাতন দমন আইনে নির্দিষ্ট ধরনের সহিংসতা ও নির্যাতনের বিরুদ্ধে সুরক্ষার বিধান রয়েছে। আইনি সহায়তার বিষয়ে জানতে আইনগত সহায়তা অধিদপ্তরের টোল-ফ্রি নম্বর ${BangladeshHotlines.LEGAL_AID_BANGLA}-তে কল করুন।",
      category = TipCategory.LEGAL_RIGHTS,
      legalActRef = "Women & Children Repression Act 2000 (Act VIII of 2000)",
      sourceOrganization = "National Legal Aid Services Organization (NLASO), Ministry of Law",
      sourceReferenceUrl = "https://nlaso.gov.bd/",
      lastReviewed = "Reviewed 2026-11"
    ),
    SafetyTip(
      id = "tip_3",
      titleEn = "Cyberbullying & Social Media Harassment",
      titleBn = "সাইবার হয়রানি ও অনলাইন নিরাপত্তা",
      summaryEn = "Preserve URLs/screenshots before blocking and contact PCSW (01320000888).",
      summaryBn = "ব্লক করার আগে স্ক্রিনশট ও লিংক সংরক্ষণ করে PCSW (০১৩২০০০০৮৮৮)-তে যোগাযোগ করুন।",
      detailsEn = "If facing cyber harassment or blackmail, do NOT delete messages or chat logs. Capture full screenshots with URLs and timestamps, then contact Police Cyber Support for Women (PCSW) at 01320000888 or cybersupport.women@police.gov.bd.",
      detailsBn = "অনলাইনে হেনস্তা বা ব্ল্যাকমেইলের শিকার হলে মেসেজ ডিলিট করবেন না। স্ক্রিনশট ও প্রোফাইল লিঙ্ক সংরক্ষণ করুন এবং Police Cyber Support for Women (PCSW) হটলাইন ০১৩২-০০০০৮৮৮ অথবা ৯৯৯-এ যোগাযোগ করুন।",
      category = TipCategory.CYBER_SAFETY,
      legalActRef = "Police Cyber Support for Women (PCSW) Official Protocol",
      sourceOrganization = "Bangladesh Police Cyber Support for Women (PCSW)",
      sourceReferenceUrl = "https://www.police.gov.bd/en/hot_line_number",
      lastReviewed = "Reviewed 2026-11"
    ),
    SafetyTip(
      id = "tip_4",
      titleEn = "Evening & Night Walking Protocols",
      titleBn = "সন্ধ্যা বা রাতের বেলা একা চলাচলের নিয়ম",
      summaryEn = "Stay on illuminated main streets and move into open shops if followed.",
      summaryBn = "আলোকিত প্রধান সড়ক ব্যবহার করুন, অনুসরণের সন্দেহ হলে খোলা দোকানে প্রবেশ করুন।",
      detailsEn = "Keep situational awareness by avoiding noise-cancelling earphones in isolated areas. If you believe someone is following you, enter an open pharmacy or shop, open Journey Monitor or Fake Call, and contact a trusted person or 999.",
      detailsBn = "নির্জন এলাকায় দুই কানে হেডফোন পরিহার করুন। পেছনে কেউ অনুসরণ করছে সন্দেহ হলে খোলা দোকান বা ফার্মেসিতে যান এবং বিশ্বস্ত পরিচিতি বা ৯৯৯-এ যোগাযোগ করুন।",
      category = TipCategory.STREET_SAFETY,
      sourceOrganization = "Bangladesh National Emergency Service (999) Safety Tips",
      sourceReferenceUrl = "https://nhd.gov.bd/",
      lastReviewed = "Reviewed 2026-11"
    ),
    SafetyTip(
      id = "tip_5",
      titleEn = "Medical Emergency & Immediate First Aid",
      titleBn = "জরুরি প্রাথমিক চিকিৎসা ও সহায়তা",
      summaryEn = "Call 999 for ambulance or visit a hospital One-Stop Crisis Centre (OCC).",
      summaryBn = "অ্যাম্বুলেন্সের জন্য ৯৯৯ কল করুন বা সরকারি হাসপাতালের OCC-তে যান।",
      detailsEn = "In case of injury, fainting, or assault trauma, dial 999 for emergency ambulance dispatch or seek immediate care at the nearest medical college One-Stop Crisis Centre (OCC).",
      detailsBn = "আঘাত বা অজ্ঞান হলে জরুরি অ্যাম্বুলেন্সের জন্য ৯৯৯ অথবা নিকটস্থ সরকারি মেডিকেল কলেজের ওয়ান-স্টপ ক্রাইসিস সেন্টারে (OCC) যোগাযোগ করুন।",
      category = TipCategory.FIRST_AID,
      sourceOrganization = "Ministry of Women & Children Affairs (OCC) / NHSS 999",
      sourceReferenceUrl = "https://mowca.gov.bd/",
      lastReviewed = "Reviewed 2026-11"
    )
  )

  private val _tipsFlow = MutableStateFlow(tips)
  val tipsFlow: StateFlow<List<SafetyTip>> = _tipsFlow.asStateFlow()

  fun getTipsByCategory(category: TipCategory?): List<SafetyTip> {
    return if (category == null) tips else tips.filter { it.category == category }
  }
}
