#!/usr/bin/env bash
# Build Coach Fitness Calisthenics APK without Gradle: aapt2 + javac + d8 + apksigner.
# Reuses the Android toolchain already downloaded for ULTRON Mobile (../ultron-mobile/tools).
set -euo pipefail
cd "$(dirname "$0")"

TOOLS="../ultron-mobile/tools"
JAVA_HOME="$PWD/$TOOLS/jdk"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
BT=$(ls -d "$TOOLS"/sdk/build-tools/android-* | head -1)
PLATFORM=$(ls -d "$TOOLS"/sdk/platforms/android-* | head -1)
ANDROID_JAR="$PLATFORM/android.jar"
AAPT2="$BT/aapt2"
D8="$BT/d8"
ZIPALIGN="$BT/zipalign"
APKSIGNER="$BT/apksigner"
echo "build-tools: $BT"
echo "platform:    $PLATFORM"
"$JAVA_HOME/bin/java" -version

# Les images sont versionnées en base64 (assets/*.b64) : on les décode si absentes.
mkdir -p res/drawable
[ -f res/drawable/coach.jpg ] || base64 -d assets/coach.jpg.b64 > res/drawable/coach.jpg
[ -f res/drawable/ic_launcher.png ] || base64 -d assets/ic_launcher.png.b64 > res/drawable/ic_launcher.png
[ -f coach.jpg ] || cp res/drawable/coach.jpg coach.jpg

python3 generate_exercises.py

rm -rf build
mkdir -p build/compiled build/classes build/dex build/gen

"$AAPT2" compile --dir res -o build/compiled/res.zip
"$AAPT2" link -o build/unsigned.apk -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml --java build/gen \
  build/compiled/res.zip

find src build/gen -name '*.java' > build/sources.txt
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 \
  -classpath "$ANDROID_JAR" -d build/classes @build/sources.txt

# shellcheck disable=SC2046
"$D8" --lib "$ANDROID_JAR" --min-api 24 --output build/dex \
  $(find build/classes -name '*.class')

cp build/unsigned.apk build/with-dex.apk
(cd build/dex && zip -q ../with-dex.apk classes.dex)

"$ZIPALIGN" -f 4 build/with-dex.apk build/aligned.apk

# Le keystore et son mot de passe restent locaux et ne sont JAMAIS publiés
# sur GitHub (voir .gitignore). Le mot de passe vit dans keystore.properties.
if [ ! -f keystore.properties ]; then
  echo "KS_PASS=$(head -c 18 /dev/urandom | base64 | tr -dc 'A-Za-z0-9')" > keystore.properties
fi
# shellcheck disable=SC1091
source ./keystore.properties
if [ ! -f coach-fitness-release.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -v \
    -keystore coach-fitness-release.keystore -alias coachfitness \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=Coach Fitness, O=Kryzo, C=HT"
fi

mkdir -p ../your_files
"$APKSIGNER" sign --ks coach-fitness-release.keystore \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --out ../your_files/Coach-Fitness-Calisthenics.apk build/aligned.apk

"$APKSIGNER" verify --verbose ../your_files/Coach-Fitness-Calisthenics.apk
"$AAPT2" dump badging ../your_files/Coach-Fitness-Calisthenics.apk | sed -n '1,5p'
ls -lh ../your_files/Coach-Fitness-Calisthenics.apk
sha256sum ../your_files/Coach-Fitness-Calisthenics.apk
echo "BUILD OK"
