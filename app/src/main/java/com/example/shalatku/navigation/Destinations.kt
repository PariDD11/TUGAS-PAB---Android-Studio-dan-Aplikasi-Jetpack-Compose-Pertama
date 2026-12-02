package com.example.shalatku.navigation

import kotlinx.serialization.Serializable

// Start destination of the small nested graph inside the Tracker tab
@Serializable
object Home

// Detail screen for a single prayer, carries the prayer name as argument
@Serializable
data class PrayerDetail(val name: String)
