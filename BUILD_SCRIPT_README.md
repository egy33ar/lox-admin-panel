# build_app.py - سكريبت بناء LOX Admin Panel

سكريبت Python يغلف أوامر Gradle مع فحوصات مسبقة وتلقائية.

## المتطلبات على جهازك
| الأداة | مطلوبة؟ |
|----------|-------|
| **JDK 17** | ✅ نعم |
| **Android SDK** | ✅ نعم (أو دع Gradle يحمله) |
| **Python 3.8+** | ✅ نعم |
| **adb** (للـ --install) | اختياري |

## الاستخدام

```bash
# بناء Debug APK (للاختبار)
python build_app.py --debug

# بناء وتثبيت مباشرة على الجهاز المتصل
python build_app.py --debug --install

# بناء Release AAB (للنشر على Play Store - يتطلب keystore.properties)
python build_app.py --release

# تنظيف ثم بناء
python build_app.py --debug --clean

# تحديث رابط API ثم بناء
python build_app.py --base-url "https://api.my-server.com/" --debug

# تحديد جهاز معين للتثبيت (إذا كان أكثر من جهاز متصل)
python build_app.py --debug --install --device <device-id>

# من مجلد آخر
python build_app.py --project-dir /path/to/lox-admin-panel --debug
```

## ما يفعله السكريبت تلقائياً
1. ✅ يتحقق من وجود **JDK 17** (via `JAVA_HOME` أو `PATH`)
2. ✅ يتحقق من **Android SDK** (via `ANDROID_HOME` أو `local.properties`)
3. ✅ يتحقق من وجود `gradlew` ويمنحه صلاحية تنفيذ
4. ✅ **يحدث `BASE_URL`** في `ApiConstants.kt` إذا مررت `--base-url`
5. ✅ يتحقق من `keystore.properties` للإصدار النهائي
6. ✅ يشغل `./gradlew assembleDebug` أو `bundleRelease`
7. ✅ يثبّت APK عبر `adb` إذا طُلب `--install`

## إعداد البيئة (مرة واحدة)

### Linux/macOS
```bash
# JDK 17 (مثال: Temurin)
sudo apt install openjdk-17-jdk  # Ubuntu/Debian
brew install openjdk@17          # macOS

# Android SDK (Android Studio يثبّته تلقائياً)
# أو: sdkmanager "platforms;android-34" "build-tools;34.0.0"

# متغيرات البيئة (أضفها لـ ~/.bashrc أو ~/.zshrc)
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk  # أو مسار تثبيتك
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin
```

### Windows (PowerShell)
```powershell
# JDK 17
winget install EclipseAdoptium.Temurin.17.JDK

# Android Studio يثبّت SDK تلقائياً
# متغيرات البيئة:
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot"
$env:ANDROID_HOME = "$env:USERPROFILE\AppData\Local\Android\Sdk"
$env:PATH += ";$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\cmdline-tools\latest\bin"
```

## إعداد keystore للإصدار النهائي
```bash
# 1. أنشئ keystore
keytool -genkeypair -v -keystore keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias lox-admin-key

# 2. انسخ الـ template واملأ البيانات
cp keystore.properties.template keystore.properties
# حرر keystore.properties:
# storeFile=../keystore.jks
# storePassword=your_store_password
# keyAlias=lox-admin-key
# keyPassword=your_key_password
```

## استكشاف الأخطاء

| المشكلة | الحل |
|----------|-------|
| `java: command not found` | ثبّت JDK 17 وأضفه لـ PATH/JAVA_HOME |
| `Android SDK not found` | اضبط `ANDROID_HOME` أو أنشئ `local.properties` بـ `sdk.dir=...` |
| `gradlew: Permission denied` | `chmod +x gradlew` |
| `keystore.properties not found` | انسخ من template واملأ البيانات |
| `adb: device unauthorized` | فعّل USB Debugging على الجهاز واقبل المصادقة |
| `Multiple devices` | استخدم `--device <id>` من مخرجات `adb devices` |

## المخرجات المتوقعة
```
Debug APK:  app/build/outputs/apk/debug/app-debug.apk
Release AAB: app/build/outputs/bundle/release/app-release.aab
```