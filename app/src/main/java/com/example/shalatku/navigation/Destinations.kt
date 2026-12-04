package com.example.shalatku.navigation

import kotlinx.serialization.Serializable

// Top-level destinations: the 4 items of the bottom Navigation Bar
@Serializable
object Home

@Serializable
object Tracker

@Serializable
object Tasbih

// Route name "Log" could clash with android.util.Log, so MainActivity imports it
// with an alias: import com.example.shalatku.navigation.Log as LogRoute
@Serializable
object Log

// Secondary destination: only reachable from Tracker, carries the prayer name
@Serializable
data class PrayerDetail(val name: String)
