# Workforce.Mobile

Android (Jetpack Compose) saha uygulaması. AI Studio export'u (`Saha-Yönetimi`) buraya taşındı.

## Kurulum

1. Android SDK: VaultCourier ile aynı — `local.properties` içinde `sdk.dir=D\:\\mobileSDK`
2. Gradle wrapper VaultCourier ile paylaşımlı yapı (Gradle 9.4.1, AGP 9.2.1)
3. Proje yolu `ü` karakteri içerdiği için `gradle.properties` içinde `android.overridePathCheck=true` gerekli

## Ekranlar

- Giriş (Login)
- İşlerim / Havuz / Bildirimler / Profil (alt navigasyon)
- İş detayı

## Derleme

```powershell
cd src\Workforce.Mobile
.\gradlew.bat assembleDebug
```

## Test stratejisi (ZihinAcApp ile aynı yaklaşım)

| Tür | Komut | Ortam |
|-----|-------|-------|
| JVM unit | `.\gradlew.bat testDebugUnitTest` | Saf JUnit; Robolectric yok |
| Compose UI | `.\gradlew.bat connectedDebugAndroidTest` | Emülatör veya USB cihaz gerekir |

Compose ekran testleri `androidTest` altında `createComposeRule()` ile çalışır — cihaz/emülatör üzerinde koşar, host JDK sürümünden (Java 24 dahil) bağımsızdır.

Robolectric kullanılmıyor: Java 24 + native path sorunları nedeniyle kaldırıldı. UI doğrulaması için instrumented test tercih edilir.

```powershell
# Emülatör açıkken
$env:ANDROID_SERIAL = "emulator-5554"   # telefon da bağlıysa hedef seç
.\gradlew.bat connectedDebugAndroidTest
```

## UI doğrulama (emülatör)

```powershell
D:\mobileSDK\emulator\emulator.exe -avd Medium_Phone_API_36
.\gradlew.bat installDebug
```

Emülatörde doğrulanan ekranlar: Login, İşlerim (iş listesi), İş detayı, Havuz, Bildirimler, Profil.

## Telefona yükleme

```powershell
cd src\Workforce.Mobile
$env:ANDROID_SERIAL = "JUP0223512000145"   # adb devices ile kontrol
.\gradlew.bat installDebug
```
