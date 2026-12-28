# Luci Ultimate - Gaming Utility App

**Version:** 3.0 (Phase 1 Complete)  
**Target Device:** Infinix GT 30 Pro (8GB RAM)  
**Primary Game:** BGMI (Battlegrounds Mobile India)  
**Min SDK:** 29 (Android 10)  
**Target SDK:** 35 (Android 15)  

---

## 🎮 Overview

Luci Ultimate is a premium gaming utility app designed specifically for the Infinix GT 30 Pro and optimized for BGMI gameplay. It provides audio enhancements, performance monitoring, theme customization, and gaming tools to enhance your mobile gaming experience.

---

## ✨ Features (Phase 1)

### 🎨 **10 Premium Themes**
- Purple Neon (Default)
- Red Gaming
- Blue Cyber
- Green Matrix
- Gold Elite
- White Ghost
- Anime Style
- Space Galaxy
- Sakura Vibes
- Neon Dragon

**Dynamic Theming:**
- Import custom wallpapers (photos/GIFs)
- Automatic color extraction using Android Palette API
- Real-time theme switching with smooth animations

### 🎵 **5-Band Audio Equalizer**
- **Frequency Bands:**
  - Car/Engine (200 Hz)
  - Gun/Blast (800 Hz)
  - Chat/Voice (2500 Hz)
  - Footstep (6000 Hz)
  - Game Background (20000 Hz)

**Audio Features:**
- Real-time audio adjustment
- Volume boost (0-10 levels)
- 3 Presets: Footstep Boost, Gunfire Clarity, Voice Chat Focus
- Dual audio engine: DynamicsProcessing + Equalizer fallback

### 🎮 **Floating Gaming Overlay**
- Draggable EQ button
- Expandable control panel
- Persistent foreground service
- Drag-to-delete functionality

### 📊 **Performance Monitor**
- Real-time battery level
- Battery temperature (with overheat warnings)
- RAM usage display
- Internet ping monitoring

### 🎯 **Game Library**
- Automatic game detection
- Quick launch buttons
- Supported games: BGMI, COD Mobile, Mobile Legends, Asphalt 9

### 🎨 **Premium UI**
- Glassmorphic cards with blur effects
- Neon glowing buttons with gradients
- 50 animated particles background
- AMOLED dark theme optimized
- Smooth 300ms page transitions

---

## 🔧 Technical Stack

**Language:** Kotlin 1.9.22  
**Build Tool:** Gradle 8.9  
**Android SDK:** 29-35  

**Dependencies:**
- AndroidX Core KTX 1.12.0
- AndroidX AppCompat 1.6.1
- Material Design 3 (1.11.0)
- AndroidX Palette (color extraction)
- Gson (JSON parsing)
- Kotlin Coroutines

**Architecture:**
```
com.luci.ultimate/
├── MainActivity.kt              # Main UI with 5 tabs
├── managers/
│   └── ThemeManager.kt         # Theme switching & color extraction
├── models/
│   └── Theme.kt                # Theme data classes
├── services/
│   └── AudioBoostService.kt    # Audio EQ + floating overlay
└── ui/
    ├── GlassmorphicCard.kt     # Custom card view
    ├── NeonButton.kt           # Glowing button widget
    └── ParticleBackgroundView.kt # Animated background
```

---

## 📦 Installation

### **Build from Source:**

1. **Clone repository:**
   ```bash
   git clone https://github.com/fdfardinnsar92-art/luci-ultimate.git
   cd luci-ultimate
   ```

2. **Open in Android Studio:**
   - File → Open → Select project folder
   - Wait for Gradle sync

3. **Build APK:**
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - APK location: `app/build/outputs/apk/debug/`

4. **Install on device:**
   ```bash
   adb install app-debug.apk
   ```

---

## 🔐 Permissions

The app requires the following permissions:

- **MODIFY_AUDIO_SETTINGS** - Audio equalizer control
- **FOREGROUND_SERVICE** - Background audio processing
- **POST_NOTIFICATIONS** - Service notifications
- **SYSTEM_ALERT_WINDOW** - Floating overlay
- **INTERNET** - Network diagnostics
- **ACCESS_NOTIFICATION_POLICY** - DND toggle
- **WRITE_SETTINGS** - Brightness control
- **READ_MEDIA_IMAGES** - Wallpaper import

All permissions are explained in-app before requesting.

---

## ⚠️ Safety & Compliance

**This app does NOT:**
- ❌ Modify game files
- ❌ Bypass anti-cheat systems
- ❌ Require root access
- ❌ Make false FPS improvement claims
- ❌ Use unsafe audio amplification

**Safe audio levels:** Boost limited to safe ranges  
**Device compatibility:** Works on Android 10+ devices  
**OEM features:** Some features depend on device manufacturer  

---

## 🚧 Roadmap

### **Phase 2 (Planned)**
- 6 AI Characters (LUCI, NOVA, REX, AURA, TITAN, PIXEL)
- Text-to-Speech voice assistant
- AI performance advisor (OFF/SUGGEST/AUTO modes)
- Per-game profiles
- BGMI sensitivity manager

### **Phase 3 (Future)**
- Performance benchmark system
- Gaming session reports
- Advanced network diagnostics
- Settings backup/restore
- Game tuner (device-dependent)

---

## 📸 Screenshots

*(Coming soon after device testing)*

---

## 🤝 Contributing

This is currently a personal project. If you'd like to contribute:

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

---

## 📄 License

*(Add your chosen license here - MIT, Apache 2.0, GPL, etc.)*

---

## 👨‍💻 Developer

**Project:** Luci Ultimate  
**Developer:** fdfar  
**Repository:** https://github.com/fdfardinnsar92-art/luci-ultimate  
**Version:** 3.0 - Phase 1  
**Date:** December 28, 2026  

---

## 📝 Changelog

### v3.0 - Phase 1 (December 28, 2026)
- ✅ Initial release
- ✅ 10 premium themes with dynamic colors
- ✅ 5-band audio equalizer with presets
- ✅ Floating overlay system
- ✅ Performance monitoring
- ✅ Game library
- ✅ Premium glassmorphic UI
- ✅ Particle background animations

---

## 🐛 Known Issues

- Physical device testing pending on Infinix GT 30 Pro
- Some OEM-specific features may not work on all devices
- Audio effects effectiveness varies by device hardware

---

## 📧 Support

For issues, questions, or feedback:
- Open an issue on GitHub
- Provide device model, Android version, and error logs

---

## ⚡ Performance Notes

**Optimized for:**
- Infinix GT 30 Pro (8GB RAM)
- Android 10+ devices
- AMOLED displays
- Gaming scenarios

**Resource usage:**
- APK size: ~5-10 MB
- RAM usage: ~50-100 MB
- Battery impact: Minimal (foreground service optimized)

---

## 🎯 Disclaimer

This app is a utility tool designed to enhance your gaming experience. It does not guarantee competitive advantages, FPS improvements, or game performance boosts. Use responsibly and in accordance with game terms of service.

**Not affiliated with:**
- BGMI / Krafton
- Infinix Mobile
- Any game developers

---

**Made with 💜 for mobile gamers**
