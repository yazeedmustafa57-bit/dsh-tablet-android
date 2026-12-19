#!/bin/bash
# Baut die DSH-Tablet-APK von Hand (aapt2 + javac + d8 + apksigner) – kein Android Studio noetig.
# Voraussetzungen: JDK 17+, Android SDK (platforms;android-35, build-tools;35.0.0).
# Umgebungsvariablen: ANDROID_SDK (Default ~/android-sdk), AAPT2, ZIPALIGN (fuer arm64+QEMU-Testbox)
set -e
cd "$(dirname "$0")"
SDK="${ANDROID_SDK:-$HOME/android-sdk}"
BT="$SDK/build-tools/35.0.0"
AAPT2="${AAPT2:-$BT/aapt2}"
ZIPALIGN="${ZIPALIGN:-$BT/zipalign}"
AJAR="$SDK/platforms/android-35/android.jar"
OUT="DSH-Tablet.apk"
WORK="/tmp/dsh-apk-build"
rm -rf "$WORK"; mkdir -p "$WORK/classes" "$WORK/dex"

echo "== App-Symbole + Web-App in die APK kopieren =="
python3 android-webview/tools/make_icon.py
cp index.html manifest.webmanifest sw.js icon.svg android-webview/app/src/main/assets/

echo "== Ressourcen + Manifest (aapt2) =="
"$AAPT2" compile --dir android-webview/app/src/main/res -o "$WORK/compiled.zip"
# aapt2 direkt braucht das package-Attribut (Gradle wuerde es aus der namespace-Angabe nehmen)
sed 's/<manifest/<manifest package="de.dshtablet"/' \
  android-webview/app/src/main/AndroidManifest.xml > "$WORK/AndroidManifest.xml"
"$AAPT2" link -o "$WORK/app-unsigned.apk" -I "$AJAR" \
  --manifest "$WORK/AndroidManifest.xml" \
  -A android-webview/app/src/main/assets \
  --auto-add-overlay "$WORK/compiled.zip" \
  --min-sdk-version 26 --target-sdk-version 35 --version-code 11 --version-name 11.0

echo "== Java kompilieren + dexen =="
javac -cp "$AJAR" -d "$WORK/classes" \
  android-webview/app/src/main/java/de/dshtablet/MainActivity.java
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
  --classpath "$AJAR" --output "$WORK/dex" "$WORK"/classes/de/dshtablet/*.class
(cd "$WORK/dex" && zip -q "$WORK/app-unsigned.apk" classes.dex)

echo "== Ausrichten + signieren =="
"$ZIPALIGN" -p 4 "$WORK/app-unsigned.apk" "$WORK/app-aligned.apk"
# WICHTIG: Signing-Key ausserhalb $WORK behalten, sonst ist jede APK anders signiert
# und Android verweigert Updates ueber die alte Version.
KEYSTORE="${DSH_KEYSTORE:-$HOME/.dsh-apk/debug.keystore}"
mkdir -p "$(dirname "$KEYSTORE")"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias dsh -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=DSH Tablet, O=DSH Tablet, C=DE" >/dev/null 2>&1
fi
java -jar "$BT/lib/apksigner.jar" sign --ks "$KEYSTORE" \
  --ks-pass pass:android --key-pass pass:android \
  --out "$OUT" "$WORK/app-aligned.apk"
java -jar "$BT/lib/apksigner.jar" verify --print-certs "$OUT" | head -3
echo "FERTIG: $OUT ($(du -h "$OUT" | cut -f1)) – auf dem Tablet antippen zum Installieren."
