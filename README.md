# VIP Chat (trial)

**Unofficial client.** This app uses the Telegram API and is based on the open-source Telegram Web K ([morethanwords/tweb](https://github.com/morethanwords/tweb), GPL v3). It is not made or endorsed by Telegram. The Telegram name and logo are trademarks of Telegram and are not used as this app's name or icon.

This is an Android WebView wrapper that bundles the built Web K client and serves it to the WebView from a small local server on 127.0.0.1:18734.

## Trial status
- Trial build, **not tested on a real device**. Compiles and the signature verifies; it was only run as a web page in desktop Chrome.
- The trial APK uses the API ID/hash that ships in the upstream tweb repo's `.env` (public upstream). Do **not** share or redistribute this APK. A real release must use its owner's own API ID from https://my.telegram.org.
- No real push notifications when the app is closed. No custom app icon.
- No ghost mode or similar features: Telegram's API terms forbid changing read status, typing, etc.

## Look
`app/ayu.css` is a plain CSS file the wrapper adds to the web client's index.html (accent color, system font, rounded corners), modeled on the user's own AyuGram screenshots. It is a first pass: only the login screen was checked against a render. Chat list, chat and settings views are unverified.

## Source and license
GPL v3 (see `LICENSE`, copied from upstream tweb). This repo has the wrapper source (`app/`) and the build steps (`build.sh`). The web client is upstream tweb at commit `fde1555797589ced77f0ef29f01299f0449041b8`, built with one local change: `sourcemap: false` in `vite.config.ts` (to fit in 2 GB RAM). To keep the APK under 25 MB, the emoji images in `assets/img/emoji` were re-encoded to WebP (quality 55) and kept under their `.png` names; the local server detects WebP and sends the right content type. Upstream copyright notices stay with their source files.

No secrets or keystores are in this repo.
