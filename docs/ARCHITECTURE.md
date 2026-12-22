# Architecture

## Dependency Direction

```text
ui/clock -> domain -> data
            ^
       core/time
```

- `domain` contains plain clock models and repository contracts.
- `core/time` contains deterministic time formatting and Compose-independent clock rules.
- `data` owns DataStore persistence and maps storage values to domain enums.
- `ui/clock` owns the ViewModel, layout, interaction, and animation.
- `ui/theme` contains only visual tokens shared by future screens.

The Compose layer never reads or writes preferences directly. The ViewModel never formats clock
text. Time conversion is a pure function, so UTC/local behavior is tested without Android.

## Current Feature Slice

1. `ClockSettings` owns layout, theme, board mode, display toggles, station fields, and font scale.
2. `ClockSettingsRepository` exposes one complete settings flow.
3. `DataStoreClockSettingsRepository` persists all settings in a single atomic edit.
4. `ClockViewModel` keeps immediate UI state and serializes saves with a mutex.
5. `ClockFormatter` produces primary, secondary, date, and zone label text.
6. `ClockScreen` owns the immersive shell, auto-hide controls, and settings-sheet route.
7. `ClockLayouts.kt` contains the four independent layout composables and shared clock elements.
8. `ClockSettingsSheet.kt` edits a draft and applies it atomically.
9. `CallsignResolver` maps callsign prefixes to DXCC entities and flags without network access.
10. `LiveClockDataRepository` combines NOAA SWPC and HamQSL with independent cache fallback.
11. `DataRefreshInterval` restarts the foreground refresh loop when the user changes it.

## Extension Points

- Add callsign/grid and propagation data as independent feature packages.
- Replace the single full-screen route with a top-level shell only when a second real screen exists.

## Interaction Contract

- Primary clock starts as UTC.
- Tapping the large clock toggles primary between UTC and local time.
- Horizontal swipes cycle layouts, vertical swipes cycle data-board modes, and a 500ms double-tap
  toggles between deep-space and amber themes.
- The top-right control group provides settings and exit; manual refresh stays beside the
  data-source/update-time line.
- The primary and secondary clocks always carry explicit `UTC` or `LOCAL · UTC±HH` labels.
- The selection persists across process restarts.
- The large clock is exposed as a button to accessibility services.
