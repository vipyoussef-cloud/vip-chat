#!/bin/sh
# Build steps used for the trial APK (no Gradle). Needs: Node + pnpm, Android build-tools 33, android.jar (API 33), kotlinc 1.9.x, JDK 17.
# 1) Web client:
#    git clone https://github.com/morethanwords/tweb && cd tweb && git checkout fde1555797589ced77f0ef29f01299f0449041b8
#    pnpm install --frozen-lockfile
#    Put YOUR OWN api id/hash in .env (VITE_API_ID / VITE_API_HASH) from https://my.telegram.org
#    In vite.config.ts set `sourcemap: false` (only to save RAM), then: npx vite build
#    Copy tweb's public/assets, public/changelogs etc. into dist/ if they are missing, then delete *.map.
# 2) Put dist/ at stage/assets/web, then:
aapt2 link -o out/base.apk -I android.jar --manifest app/AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 33 --version-code 1 --version-name 0.1-trial
kotlinc -cp android.jar app/MainActivity.kt -d out/cls
d8 --release --min-api 26 --lib android.jar --output out $(find out/cls -name '*.class') kotlin-stdlib.jar
cp out/base.apk out/stage.apk && zip -q -j out/stage.apk out/classes.dex && (cd stage && zip -q -r ../out/stage.apk assets)
zipalign -f -p 4 out/stage.apk out/aligned.apk
apksigner sign --ks YOUR.keystore --out VIP-Chat.apk out/aligned.apk
