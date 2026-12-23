package com.example.domain.model

enum class TravelMode(val labelEn: String, val labelBn: String) {
  WALKING("Walk", "পায়ে হাঁটা"),
  RICKSHAW("Rickshaw", "রিকশা"),
  CNG_AUTO("CNG", "সিএনজি"),
  BUS("Bus", "বাস"),
  RIDE_SHARE("Ride-share", "রাইড-শেয়ার"),
  CAR("Car", "গাড়ি"),
  TRAIN("Train", "ট্রেন")
}

enum class JourneyStatus {
  NOT_STARTED,
  IN_PROGRESS,
  SAFE_ARRIVED,
  ALERT_TRIGGERED,
  CANCELLED
}

data class Journey(
  val id: String,
  val startLocation: String,
  val destination: String,
  val expectedArrivalMinutes: Int,
  val travelMode: TravelMode,
  val notes: String = "",
  val vehiclePlateNumber: String = "",
  val driverInfo: String = "",
  val status: JourneyStatus = JourneyStatus.NOT_STARTED,
  val startTimeMillis: Long = System.currentTimeMillis(),
  val lastLocation: GeoLocation? = null
)
