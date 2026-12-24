package com.example.model

import androidx.compose.runtime.Immutable

/** Language preference entry displayed inside Step 2 of the MonoOS 7 Setup Wizard. */
@Immutable
data class MonoOs7LanguageOption(
  val code: String,
  val englishName: String,
  val nativeLabel: String,
)

/** Country/region preference entry displayed inside Step 3 of the MonoOS 7 Setup Wizard. */
@Immutable
data class MonoOs7RegionOption(
  val code: String,
  val name: String,
  val regionTag: String,
  val pinnedTop: Boolean = false,
)

object MonoOs7SetupCatalog {
  val LANGUAGES: List<MonoOs7LanguageOption> =
    listOf(
      MonoOs7LanguageOption("en", "English", "English (Default)"),
      MonoOs7LanguageOption("hi", "Hindi", "हिन्दी"),
      MonoOs7LanguageOption("hinglish", "Hinglish", "Hindi + English"),
      MonoOs7LanguageOption("gu", "Gujarati", "ગુજરાતી"),
      MonoOs7LanguageOption("kn", "Kannada", "ಕನ್ನಡ"),
      MonoOs7LanguageOption("mr", "Marathi", "मराठी"),
      MonoOs7LanguageOption("ta", "Tamil", "தமிழ்"),
      MonoOs7LanguageOption("te", "Telugu", "తెలుగు"),
      MonoOs7LanguageOption("bn", "Bengali", "বাংলা"),
      MonoOs7LanguageOption("ml", "Malayalam", "മലയാളം"),
      MonoOs7LanguageOption("pa", "Punjabi", "ਪੰਜਾਬੀ"),
      MonoOs7LanguageOption("ur", "Urdu", "اردو"),
    )

  /** India is intentionally pinned first as the primary region. */
  val REGIONS: List<MonoOs7RegionOption> =
    listOf(
      MonoOs7RegionOption("IN", "India", "Asia · +91", pinnedTop = true),
      MonoOs7RegionOption("US", "United States", "North America · +1"),
      MonoOs7RegionOption("GB", "United Kingdom", "Europe · +44"),
      MonoOs7RegionOption("CA", "Canada", "North America · +1"),
      MonoOs7RegionOption("AU", "Australia", "Oceania · +61"),
      MonoOs7RegionOption("AE", "United Arab Emirates", "Middle East · +971"),
      MonoOs7RegionOption("SG", "Singapore", "Asia · +65"),
      MonoOs7RegionOption("DE", "Germany", "Europe · +49"),
      MonoOs7RegionOption("FR", "France", "Europe · +33"),
      MonoOs7RegionOption("JP", "Japan", "Asia · +81"),
      MonoOs7RegionOption("KR", "South Korea", "Asia · +82"),
      MonoOs7RegionOption("ID", "Indonesia", "Asia · +62"),
      MonoOs7RegionOption("MY", "Malaysia", "Asia · +60"),
      MonoOs7RegionOption("PH", "Philippines", "Asia · +63"),
      MonoOs7RegionOption("NP", "Nepal", "Asia · +977"),
      MonoOs7RegionOption("BD", "Bangladesh", "Asia · +880"),
      MonoOs7RegionOption("LK", "Sri Lanka", "Asia · +94"),
      MonoOs7RegionOption("SA", "Saudi Arabia", "Middle East · +966"),
      MonoOs7RegionOption("QA", "Qatar", "Middle East · +974"),
      MonoOs7RegionOption("BR", "Brazil", "South America · +55"),
      MonoOs7RegionOption("MX", "Mexico", "North America · +52"),
      MonoOs7RegionOption("ZA", "South Africa", "Africa · +27"),
      MonoOs7RegionOption("NZ", "New Zealand", "Oceania · +64"),
      MonoOs7RegionOption("IT", "Italy", "Europe · +39"),
      MonoOs7RegionOption("ES", "Spain", "Europe · +34"),
      MonoOs7RegionOption("NL", "Netherlands", "Europe · +31"),
    )
}
