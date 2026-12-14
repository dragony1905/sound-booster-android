# 🔊 Sound Booster (Android)

Android cihazlar için **Material 3** koyu tema arayüzüne sahip, `LoudnessEnhancer` API tabanlı sistem genelinde ses güçlendirici uygulaması.

---

## 📥 APK İndirme

**[⬇️ SoundBooster.apk dosyasını indir](https://github.com/dragony1905/sound-booster-android/releases/latest/download/SoundBooster.apk)**

Tüm sürümler: [Releases](https://github.com/dragony1905/sound-booster-android/releases)

### Kurulum Adımları
1. Yukarıdaki bağlantıdan `SoundBooster.apk` dosyasını indirin.
2. İndirilen dosyaya dokunun.
3. Android güvenlik uyarısı çıkarsa **Bu kaynaktan izin ver** seçeneğini onaylayıp kurulumu tamamlayın.

---

## ✨ Özellikler

| Özellik | Açıklama |
| :--- | :--- |
| **Ekstra Ses Güçlendirme** | `LoudnessEnhancer` ile **%0 – %200** (+20.0 dB'ye kadar) ses artışı |
| **Hızlı Ön Ayarlar** | **Normal (%0)**, **Müzik (%60)**, **Konuşma (%85)**, **Film (%120)**, **Maksimum (%200)** |
| **Arka Plan Servisi** | Uygulama kapansa bile bildirim çubuğundan kontrol ve tek dokunuşla **Durdur** |
| **Cihaz Medya Sesi** | Sistem medya ses düzeyini uygulama içinden doğrudan ayarlama |
| **Güvenlik Uyarısı** | %120 ve üzeri seviyelerde hoparlör ve kulak sağlığı için uyarı |

---

## 🛠️ Teknik Detaylar ve Proje Yapısı

- **Dil:** Kotlin
- **Arayüz:** Material Components 3 (`ViewBinding`, Koyu Tema)
- **Minimum SDK:** API 26 (Android 8.0 Oreo)
- **Hedef SDK:** API 34 (Android 14)
- **Otomatik Derleme:** GitHub Actions (`ubuntu-latest`, JDK 17, Gradle 8.7)

```text
sound-booster-android/
├── .github/workflows/build.yml
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/soundbooster/app/
│       │   ├── AudioBoosterService.kt
│       │   └── MainActivity.kt
│       └── res/
│           ├── layout/activity_main.xml
│           └── values/themes.xml
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```
