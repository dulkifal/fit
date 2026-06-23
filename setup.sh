#!/bin/bash

# Exit immediately if a command exits with a non-zero status
set -e

echo "=== FIT Setup & Build Script ==="
echo "This script will help you compile and install the app on a physical device without Android Studio."
echo ""

# 1. Check for Homebrew
if ! command -v brew &> /dev/null; then
    echo "ERROR: Homebrew is not installed. Please install it first from https://brew.sh"
    exit 1
fi

# 2. Check for Java (JDK 17)
echo "Checking for Java..."
if ! command -v java &> /dev/null; then
    echo "Java not found. Installing OpenJDK 17 via Homebrew..."
    brew install openjdk@17
    # Link openjdk
    sudo ln -sfn /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk || true
else
    java_ver=$(java -version 2>&1 | head -n 1)
    echo "Found Java: $java_ver"
fi

# 3. Install Android Platform Tools (adb)
echo "Checking for adb..."
if ! command -v adb &> /dev/null; then
    echo "Installing android-platform-tools (adb) via Homebrew..."
    brew install --cask android-platform-tools
else
    echo "Found adb: $(adb --version | head -n 1)"
fi

# 4. Install Android SDK Command Line Tools
echo "Checking for Android SDK..."
SDK_PATH=""
if [ -d "$HOME/Library/Android/sdk" ]; then
    SDK_PATH="$HOME/Library/Android/sdk"
elif [ -d "/opt/homebrew/share/android-commandlinetools" ]; then
    SDK_PATH="/opt/homebrew/share/android-commandlinetools"
elif [ -d "/usr/local/share/android-commandlinetools" ]; then
    SDK_PATH="/usr/local/share/android-commandlinetools"
fi

if [ -z "$SDK_PATH" ]; then
    echo "Android SDK not found. Installing android-commandlinetools via Homebrew..."
    brew install --cask android-commandlinetools
    if [ -d "/opt/homebrew/share/android-commandlinetools" ]; then
        SDK_PATH="/opt/homebrew/share/android-commandlinetools"
    else
        SDK_PATH="/usr/local/share/android-commandlinetools"
    fi
fi

echo "Android SDK Path: $SDK_PATH"

# Write local.properties for Gradle
echo "Writing local.properties..."
echo "sdk.dir=$SDK_PATH" > local.properties

# Automatically accept SDK licenses
echo "Accepting Android SDK licenses..."
if [ -f "$SDK_PATH/cmdline-tools/latest/bin/sdkmanager" ]; then
    yes | "$SDK_PATH/cmdline-tools/latest/bin/sdkmanager" --licenses || true
fi

# 5. Connect Physical Android Device Check
echo ""
echo "=== Connect Your Android Device ==="
echo "1. Enable 'Developer Options' on your device (Go to Settings -> About Phone -> tap 'Build Number' 7 times)."
echo "2. Enable 'USB Debugging' in Settings -> Developer Options."
echo "3. Connect your phone to this Mac via USB cable."
echo "4. Allow USB Debugging authorization prompt on your phone screen."
echo ""
read -p "Press [Enter] once your device is connected and USB Debugging is authorized..."

echo "Checking connected devices..."
adb devices

# 6. Build the APK
echo "Compiling the APK using Gradle Wrapper (Performing a clean build)..."
chmod +x gradlew
./gradlew clean assembleDebug

# 7. Install the APK
echo "Installing the compiled APK to your connected device..."
adb install app/build/outputs/apk/debug/app-debug.apk

echo ""
echo "=== Success ==="
echo "FIT has been built and installed on your device successfully!"
echo "Check your phone's app drawer for the 'FIT' icon."
