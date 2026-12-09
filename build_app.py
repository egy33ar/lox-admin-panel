#!/usr/bin/env python3
"""
LOX Admin Panel - Build Script
بناء تطبيق Android باستخدام Python wrapper لـ Gradle

المتطلبات على جهازك:
- JDK 17 (في PATH أو JAVA_HOME)
- Android SDK (في ANDROID_HOME أو local.properties)
- Gradle Wrapper (موجود في المشروع: ./gradlew)
"""

import os
import sys
import subprocess
import shutil
import argparse
from pathlib import Path
from typing import Optional, List


class Colors:
    GREEN = '\033[92m'
    RED = '\033[91m'
    YELLOW = '\033[93m'
    BLUE = '\033[94m'
    BOLD = '\033[1m'
    END = '\033[0m'


def print_step(msg: str):
    print(f"{Colors.BLUE}{Colors.BOLD}▶ {msg}{Colors.END}")


def print_success(msg: str):
    print(f"{Colors.GREEN}✓ {msg}{Colors.END}")


def print_error(msg: str):
    print(f"{Colors.RED}✗ {msg}{Colors.END}")


def print_warning(msg: str):
    print(f"{Colors.YELLOW}⚠ {msg}{Colors.END}")


def run_cmd(cmd: List[str], cwd: Path, env: Optional[dict] = None) -> subprocess.CompletedProcess:
    """تشغيل أمر وطباعة المخرجات مباشرة"""
    print(f"{Colors.YELLOW}$ {' '.join(cmd)}{Colors.END}")
    result = subprocess.run(cmd, cwd=cwd, env=env, capture_output=False, text=True)
    return result


def check_java() -> bool:
    """التحقق من وجود JDK 17+"""
    java_home = os.environ.get('JAVA_HOME')
    if java_home:
        java_bin = Path(java_home) / 'bin' / ('java.exe' if os.name == 'nt' else 'java')
        if java_bin.exists():
            print_success(f"JAVA_HOME: {java_home}")
            return True

    # محاولة java من PATH
    result = subprocess.run(['java', '-version'], capture_output=True, text=True)
    if result.returncode == 0:
        print_success("Java موجودة في PATH")
        return True

    print_error("JDK 17 غير موجود. ثبّت Temurin/OpenJDK 17 وأضفه لـ PATH أو JAVA_HOME")
    return False


def check_android_sdk(project_dir: Path) -> bool:
    """التحقق من Android SDK"""
    # 1. متغير البيئة
    android_home = os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT')
    if android_home and Path(android_home).exists():
        print_success(f"ANDROID_HOME: {android_home}")
        return True

    # 2. local.properties في المشروع
    local_props = project_dir / 'local.properties'
    if local_props.exists():
        content = local_props.read_text()
        for line in content.splitlines():
            if line.startswith('sdk.dir'):
                sdk_dir = line.split('=', 1)[1].strip()
                if Path(sdk_dir).exists():
                    print_success(f"SDK من local.properties: {sdk_dir}")
                    return True

    print_warning("Android SDK غير مُكوّن. سيحاول Gradle تحميله تلقائياً (يتطلب رخصة).")
    print_warning("أفضل: اضبط ANDROID_HOME أو أنشئ local.properties بـ sdk.dir=...")
    return True  # ليس خطأ فادح، Gradle قد ينجح


def check_gradlew(project_dir: Path) -> Path:
    """التحقق من وجود gradlew"""
    gradlew = project_dir / ('gradlew.bat' if os.name == 'nt' else 'gradlew')
    if not gradlew.exists():
        print_error("gradlew غير موجود. شغّل `gradle wrapper` أولاً.")
        sys.exit(1)
    # تأكد من صلاحية التنفيذ
    if os.name != 'nt':
        gradlew.chmod(0o755)
    return gradlew


def update_base_url(project_dir: Path, base_url: str):
    """تحديث BASE_URL في ApiConstants.kt"""
    api_constants = project_dir / 'app' / 'src' / 'main' / 'java' / 'com' / 'lox' / 'admin' / 'data' / 'api' / 'ApiConstants.kt'
    if not api_constants.exists():
        print_error(f"ملف ApiConstants.kt غير موجود: {api_constants}")
        return False

    content = api_constants.read_text(encoding='utf-8')
    if 'const val BASE_URL = "https://api.lox-sms.com/"' in content:
        new_content = content.replace(
            'const val BASE_URL = "https://api.lox-sms.com/"',
            f'const val BASE_URL = "{base_url}"'
        )
        api_constants.write_text(new_content, encoding='utf-8')
        print_success(f"تم تحديث BASE_URL إلى: {base_url}")
        return True
    elif 'const val BASE_URL =' in content:
        print_warning("BASE_URL موجود لكن بقيمة مختلفة، تخطيت التحديث التلقائي.")
        return True
    else:
        print_error("لم يتم العثور على ثابت BASE_URL في ApiConstants.kt")
        return False


def setup_keystore_properties(project_dir: Path) -> bool:
    """التحقق من keystore.properties للإصدار النهائي"""
    keystore_props = project_dir / 'keystore.properties'
    template = project_dir / 'keystore.properties.template'

    if keystore_props.exists():
        print_success("keystore.properties موجود")
        return True

    if template.exists():
        print_warning("keystore.properties غير موجود. انسخ من template وأعد تعبئة البيانات للإصدار النهائي:")
        print(f"  cp {template} {keystore_props}")
        print("  ثم حرر keystore.properties وضع قيم storeFile, storePassword, keyAlias, keyPassword")
        return False
    else:
        print_warning("لا يوجد keystore.properties ولا template. الإصدار النهائي (release) سيفشل بدونه.")
        return False


def build_debug(project_dir: Path, gradlew: Path, clean: bool = False) -> bool:
    """بناء نسخة Debug"""
    print_step("بناء Debug APK...")
    cmd = [str(gradlew)]
    if clean:
        cmd.append('clean')
    cmd.append('assembleDebug')

    result = run_cmd(cmd, project_dir)
    if result.returncode == 0:
        apk_path = project_dir / 'app' / 'build' / 'outputs' / 'apk' / 'debug' / 'app-debug.apk'
        if apk_path.exists():
            size_mb = apk_path.stat().st_size / (1024 * 1024)
            print_success(f"تم البناء بنجاح: {apk_path} ({size_mb:.1f} MB)")
            return True
        else:
            print_error("البناء نجح لكن لم يتم العثور على APK")
            return False
    else:
        print_error("فشل البناء")
        return False


def build_release(project_dir: Path, gradlew: Path, clean: bool = False) -> bool:
    """بناء نسخة Release (AAB)"""
    print_step("بناء Release AAB...")

    # تحقق من keystore
    keystore_props = project_dir / 'keystore.properties'
    if not keystore_props.exists():
        print_error("keystore.properties مطلوب للإصدار النهائي. انسخ من template واملأ البيانات.")
        return False

    cmd = [str(gradlew)]
    if clean:
        cmd.append('clean')
    cmd.append('bundleRelease')

    result = run_cmd(cmd, project_dir)
    if result.returncode == 0:
        aab_path = project_dir / 'app' / 'build' / 'outputs' / 'bundle' / 'release' / 'app-release.aab'
        if aab_path.exists():
            size_mb = aab_path.stat().st_size / (1024 * 1024)
            print_success(f"تم البناء بنجاح: {aab_path} ({size_mb:.1f} MB)")
            return True
        else:
            print_error("البناء نجح لكن لم يتم العثور على AAB")
            return False
    else:
        print_error("فشل بناء الإصدار النهائي")
        return False


def install_apk(apk_path: Path, device_id: Optional[str] = None) -> bool:
    """تثبيت APK على جهاز متصل"""
    print_step(f"تثبيت {apk_path.name}...")
    cmd = ['adb']
    if device_id:
        cmd.extend(['-s', device_id])
    cmd.extend(['install', '-r', str(apk_path)])

    result = run_cmd(cmd, apk_path.parent)
    if result.returncode == 0:
        print_success("تم التثبيت بنجاح")
        return True
    else:
        print_error("فشل التثبيت. تأكد من توصيل الجهاز وتفعيل USB Debugging.")
        return False


def list_devices() -> List[str]:
    """قائمة الأجهزة المتصلة"""
    result = subprocess.run(['adb', 'devices'], capture_output=True, text=True)
    devices = []
    for line in result.stdout.strip().split('\n')[1:]:
        if line.strip() and 'device' in line and 'unauthorized' not in line:
            devices.append(line.split()[0])
    return devices


def main():
    parser = argparse.ArgumentParser(
        description='بناء تطبيق LOX Admin Panel',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
أمثلة:
  python build_app.py --debug                    # بناء Debug APK
  python build_app.py --release                  # بناء Release AAB
  python build_app.py --debug --install          # بناء وتثبيت على الجهاز
  python build_app.py --debug --clean            # تنظيف ثم بناء
  python build_app.py --base-url "https://my-api.com/" --debug  # تحديث API ثم بناء
        """
    )
    parser.add_argument('--debug', action='store_true', help='بناء Debug APK')
    parser.add_argument('--release', action='store_true', help='بناء Release AAB (يتطلب keystore)')
    parser.add_argument('--clean', action='store_true', help='تنظيف قبل البناء')
    parser.add_argument('--install', action='store_true', help='تثبيت APK بعد البناء (للـ debug فقط)')
    parser.add_argument('--device', help='معرف الجهاز للتثبيت (من adb devices)')
    parser.add_argument('--base-url', help='تحديث BASE_URL في ApiConstants.kt قبل البناء')
    parser.add_argument('--project-dir', default='.', help='مسار المشروع (افتراضي: الحالي)')

    args = parser.parse_args()

    if not args.debug and not args.release:
        parser.print_help()
        print(f"\n{Colors.RED}خطأ: يجب تحديد --debug أو --release{Colors.END}")
        sys.exit(1)

    if args.release and args.install:
        print_warning("خيار --install يعمل مع --debug فقط. تم تجاهله للإصدار النهائي.")

    project_dir = Path(args.project_dir).resolve()
    print(f"{Colors.BOLD}مشروع: {project_dir}{Colors.END}\n")

    # فحوصات أولية
    print_step("فحص المتطلبات...")
    if not check_java():
        sys.exit(1)
    check_android_sdk(project_dir)
    gradlew = check_gradlew(project_dir)

    # تحديث BASE_URL إذا طُلب
    if args.base_url:
        if not update_base_url(project_dir, args.base_url):
            sys.exit(1)

    # تحقق keystore للإصدار النهائي
    if args.release:
        if not setup_keystore_properties(project_dir):
            sys.exit(1)

    # البناء
    success = False
    if args.debug:
        success = build_debug(project_dir, gradlew, args.clean)
        if success and args.install:
            apk_path = project_dir / 'app' / 'build' / 'outputs' / 'apk' / 'debug' / 'app-debug.apk'
            devices = list_devices()
            if not devices:
                print_error("لا يوجد أجهزة متصلة. شغّل `adb devices` للتحقق.")
            elif len(devices) == 1 and not args.device:
                install_apk(apk_path, devices[0])
            elif args.device:
                if args.device in devices:
                    install_apk(apk_path, args.device)
                else:
                    print_error(f"الجهاز {args.device} غير موجود. الأجهزة: {devices}")
            else:
                print_warning(f"أجهزة متعددة: {devices}. استخدم --device لتحديد واحد.")

    elif args.release:
        success = build_release(project_dir, gradlew, args.clean)

    sys.exit(0 if success else 1)


if __name__ == '__main__':
    main()