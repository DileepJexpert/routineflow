package com.merapanchang.app.data

import java.time.ZoneId

data class City(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val zone: ZoneId
)

private fun city(id: String, name: String, lat: Double, lon: Double, zone: String) =
    City(id, name, lat, lon, ZoneId.of(zone))

// India first, then the diaspora cities the research flags as the high-ARPU
// audience (₹7,000 vs ₹600–800 domestic).
val CITIES: List<City> = listOf(
    city("delhi", "Delhi", 28.6139, 77.2090, "Asia/Kolkata"),
    city("mumbai", "Mumbai", 19.0760, 72.8777, "Asia/Kolkata"),
    city("varanasi", "Varanasi", 25.3176, 82.9739, "Asia/Kolkata"),
    city("lucknow", "Lucknow", 26.8467, 80.9462, "Asia/Kolkata"),
    city("patna", "Patna", 25.5941, 85.1376, "Asia/Kolkata"),
    city("kolkata", "Kolkata", 22.5726, 88.3639, "Asia/Kolkata"),
    city("jaipur", "Jaipur", 26.9124, 75.7873, "Asia/Kolkata"),
    city("ahmedabad", "Ahmedabad", 23.0225, 72.5714, "Asia/Kolkata"),
    city("pune", "Pune", 18.5204, 73.8567, "Asia/Kolkata"),
    city("hyderabad", "Hyderabad", 17.3850, 78.4867, "Asia/Kolkata"),
    city("bengaluru", "Bengaluru", 12.9716, 77.5946, "Asia/Kolkata"),
    city("chennai", "Chennai", 13.0827, 80.2707, "Asia/Kolkata"),
    city("dubai", "Dubai", 25.2048, 55.2708, "Asia/Dubai"),
    city("singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
    city("london", "London", 51.5074, -0.1278, "Europe/London"),
    city("new_york", "New York", 40.7128, -74.0060, "America/New_York"),
    city("toronto", "Toronto", 43.6532, -79.3832, "America/Toronto")
)

val DEFAULT_CITY: City = CITIES.first()

fun cityById(id: String?): City = CITIES.find { it.id == id } ?: DEFAULT_CITY
