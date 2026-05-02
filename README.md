# SonicAI – Smart Speaker Companion App

A premium Android application for universal Bluetooth audio control.

## Tech Stack
- **Kotlin** + **Jetpack Compose** (Material Design 3)
- **ExoPlayer (Media3)** for background music playback
- **Hilt** for dependency injection
- **Android Bluetooth A2DP API** for device scanning and connection
- **Android AudioEffect API** for 5-band EQ, BassBoost, Virtualizer
- **MVVM architecture** with StateFlow

## Project Structure
```
app/src/main/java/com/sonicai/app/
├── MainActivity.kt               # Single Activity entry point
├── SonicAIApplication.kt         # Hilt application class
├── data/
│   ├── model/                    # Data models (BluetoothDeviceModel, Track, EqPreset)
│   ├── repository/               # BluetoothRepository, MediaRepository, EqualizerRepository
│   └── preferences/              # UserPreferences (SharedPreferences)
├── service/
│   ├── AudioPlaybackService.kt   # ExoPlayer + MediaSession foreground service
│   └── BootReceiver.kt          # Auto-connect on device boot
├── di/
│   └── AppModule.kt             # Hilt DI module
└── ui/
    ├── theme/                   # Color.kt, Theme.kt (dark neon theme)
    ├── components/              # GlassCard, NeonButton, AudioVisualizer, etc.
    ├── screens/                 # Dashboard, Bluetooth, Player, Equalizer, Settings
    ├── viewmodel/               # BluetoothViewModel, PlayerViewModel, EqualizerViewModel
    └── navigation/              # NavGraph.kt, bottom nav bar
```

## Features
1. **Universal Bluetooth** – Scan, connect/disconnect any A2DP audio device
2. **Smart Dashboard** – Device info, audio visualizer, volume control
3. **Music Player** – Local playback with MediaSession (lock screen controls)
4. **5-Band Equalizer** – Real-time EQ with presets (Bass, Party, Gaming, Movie, Vocal)
5. **Voice Commands** – Hands-free control via SpeechRecognizer
6. **Premium UI** – Glassmorphism dark theme, neon glow effects, smooth animations

## Setup
1. Open `SonicAI/` in **Android Studio Hedgehog** or later
2. Sync Gradle (`File > Sync Project with Gradle Files`)
3. Run on a physical device (Bluetooth testing requires real hardware)

## Permissions Required
- `BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN` (Android 12+)
- `READ_MEDIA_AUDIO` (Android 13+) / `READ_EXTERNAL_STORAGE` (older)
- `RECORD_AUDIO` (voice commands)
- `FOREGROUND_SERVICE_MEDIA_PLAYBACK` (background playback)

## Notes
- Bluetooth A2DP `connect()` is a hidden Android API — accessed via reflection
- On Android 12+, the system handles A2DP routing automatically after pairing
- Equalizer effects require ExoPlayer to be playing audio; session is attached automatically
