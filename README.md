# Shalatku — Meeting 18: Multi-Screen Navigation Patterns

Kotlin + Jetpack Compose app (package `com.example.shalatku`). This version replaces the old
`when (selected)` + `rememberSaveable` tab switching with **one top-level `NavHost`** that drives both
the bottom Navigation Bar and the `PrayerDetail` screen.

## Task A — Routes
Defined in `app/src/main/java/com/example/shalatku/navigation/Destinations.kt`:
`Home`, `Tracker`, `Tasbih`, `Log` (top-level) and `PrayerDetail(name)` (secondary).

**`Log` vs `android.util.Log`:** I kept the route name `Log` (same as the assignment) and import it
with an alias in `MainActivity.kt`:

```kotlin
import com.example.shalatku.navigation.Log as LogRoute
```

The alias keeps the route name consistent with the other tabs, and if `android.util.Log` is ever
imported for logging, both can be used in the same file without a name clash.

## Task B — Single top-level NavHost
`ShalatkuApp()` in `MainActivity.kt`:
- `showBottomBar` hides the Navigation Bar when the current destination is `PrayerDetail`.
- Each `NavigationBarItem` is selected with `destination?.hasRoute<T>()`.
- `navigateToTopLevel()` uses `popUpTo(Home) { saveState = true }`, `launchSingleTop = true`
  and `restoreState = true`.
- All 4 tabs and `PrayerDetail` are registered as `composable<T>` destinations.
- The Log tab uses `LogScreen.kt` from the course template.

## Task C — Nested NavHost removed
`TrackerTabWithDetail` (the Meeting 17 nested `NavHost` inside the Tracker tab) is deleted.
`PrayerDetail` is now a destination of the top-level `NavHost`.

## Task D — Back-stack test table
Tested on the Android emulator (Medium Phone, API 37).

| # | Action | Expected | Actual observation |
|---|--------|----------|--------------------|
| 1 | Open the app | Home shown, Home item selected | Home screen with today's prayer times, Home item selected. ✅ |
| 2 | Tap Tracker, then Tasbih, then Home | Screen changes, selected item follows | Prayer Tracker → Tasbih → Home; the selected item moved with each tap. ✅ |
| 3 | In Tracker, tap a prayer row | Detail screen shows that prayer, Navigation Bar hidden | Tapped "Ashar": detail shows Ashar 15:10, bottom bar hidden. ✅ |
| 4 | Tap Back | Returns to Tracker, bar reappears | Both the in-app Back button and system Back return to Prayer Tracker, bar visible, Tracker selected. ✅ |
| 5 | Tap a different prayer | Detail shows the new prayer, not the previous one | Tapped "Maghrib": detail shows Maghrib 17:55, not Ashar. ✅ |
| 6 | Tap the Tracker tab repeatedly, then press system Back | Goes straight to Home, no repeated Tracker entries | Tapped Tracker 4×, one Back → Home; a second Back leaves the app, so there were no repeated Tracker entries. ✅ |
| 7 | Toggle a prayer done in Tracker, switch to Home, switch back to Tracker | `donePrayers` state is preserved correctly | Checked Subuh and Dzuhur ("2 of 5 prayers done today"), went to Home and back: still 2 of 5, both still checked. ✅ |

## Task E — Pattern justification
With exactly 4 top-level destinations, Navigation Bar is still the correct pattern, because 4 is inside
the bar's 3–5 item range and all four sections (Home, Tracker, Tasbih, Log) are opened frequently every
day, which is what the bar is best for. A Drawer would hide these daily sections behind an extra tap even
though it is meant for 5+ or rarely opened sections, and Tabs only fit different views of the same content.
If the group-project version grows to 7–8 sections, that is 2–3 items over the bar's limit of 5, so I would
not keep everything in the bar. I would keep the four frequently used sections in the Navigation Bar and move
the rarely opened ones, such as Settings, Help/About and Archive, into a Navigation Drawer, so the split
follows frequency of use and not only the item count.
