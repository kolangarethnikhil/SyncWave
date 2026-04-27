# 🎵 SyncWave - Audio Sync App

**SyncWave** lets you share audio from one Android phone to multiple phones in real-time. Perfect for parties, group listening, presentations, and more!

---

## ⚡ Quick Start

### **For First-Time Users**
👉 **Read the [Simple 10-Step User Guide](./USER_GUIDE.md)** - Perfect for anyone!

### **For Developers**
See [Development Setup](#development-setup) below.

---

## 🎯 Key Features

✅ **Host Mode** - Share audio from YouTube, Spotify, local files, podcasts  
✅ **Join Mode** - Listen to host audio with volume control  
✅ **Nearby Discovery** - Fast Bluetooth/WiFi-based connection  
✅ **QR Code Sharing** - Easy invite via QR scan  
✅ **Multi-Listener** - Multiple phones can join one host  
✅ **Real-Time Sync** - Latency tracking and sync optimization  
✅ **Works Offline** - No internet required (just local WiFi/Bluetooth)  

---

## 📱 Supported Devices

- **Android 10 or higher** (API 29+)
- Required permissions: Microphone, Camera, Location, Bluetooth, Notifications
- Works on most Android phones: Samsung, Motorola, Redmi, OnePlus, Pixel, etc.

---

## 🚀 Development Setup

### Prerequisites
- Android Studio (latest version)
- Android SDK 33 or higher
- Kotlin 1.8+
- Gradle 8.0+

### Clone & Build

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run on connected device
./gradlew installDebug
```

---

## 📂 Project Structure

```
SyncWave/
├── app/
│   ├── src/main/
│   │   ├── java/
│   │   │   ├── ui/                    # Compose UI screens
│   │   │   ├── network/               # Audio capture, server, client
│   │   │   ├── service/               # Foreground service
│   │   │   ├── nearby/                # Nearby discovery
│   │   │   └── model/                 # Data classes
│   │   ├── AndroidManifest.xml        # Permissions & services
│   │   └── res/
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 🔧 Key Components

### Audio Capture (`AudioCaptureManager.kt`)
- Captures playback audio via AudioPlaybackCaptureConfiguration (Android 10+)
- Supports media, game, and system audio
- Handles microphone fallback for older devices

### Network (`SyncWaveServer.kt` & `SyncWaveClient.kt`)
- TCP socket-based host/joiner communication
- Port 9876 for control & audio streaming
- Real-time latency calibration

### Nearby Discovery (`NearbySessionManager.kt`)
- Uses Google Nearby Connections API
- Fast WiFi and Bluetooth pairing
- Works offline on same local network

### Service (`SyncWaveService.kt`)
- Foreground service to keep audio capture alive
- Persistent notification with controls
- Handles lifecycle during app background

---

## 🐛 Known Issues & Fixes

### Issue: "Nearby discovery failed: MISSING_PERMISSION_ACCESS_COARSE_LOCATION"
**Fix:** Grant location permission in app settings or during startup dialog.

### Issue: No audio on joiner phone
**Fix:** 
1. Check host is actually playing audio
2. Verify connection shows "Connected"
3. Check joiner volume is not muted
4. Restart app and reconnect

### Issue: Host won't start sharing (Android 10)
**Fix:** 
1. Grant RECORD_AUDIO permission 
2. Check microphone is not in use by another app
3. Tap "START LIVE SHARING" again

---

## 📋 Permissions Required

| Permission | Purpose |
|-----------|---------|
| RECORD_AUDIO | Capture device audio |
| CAMERA | QR code scanning |
| MODIFY_AUDIO_SETTINGS | Volume control |
| INTERNET | Network communication |
| ACCESS_COARSE_LOCATION | Nearby discovery |
| ACCESS_FINE_LOCATION | Nearby discovery |
| BLUETOOTH_CONNECT | Nearby Bluetooth |
| BLUETOOTH_SCAN | Nearby discovery |
| BLUETOOTH_ADVERTISE | Nearby hosting |
| POST_NOTIFICATIONS | Status notifications |
| READ_MEDIA_AUDIO | Local audio access |

---

## 🔐 Privacy & Security

- **No data collection:** App does NOT send data to cloud servers
- **Local network only:** Audio streams over local WiFi/Bluetooth only
- **No authentication:** Connections based on IP address or Nearby proximity
- **Open source:** Full code transparency

---

**Built with:** Kotlin, Jetpack Compose, Android 10+  
**Last Updated:** April 27, 2026  
**Version:** 1.0.0

