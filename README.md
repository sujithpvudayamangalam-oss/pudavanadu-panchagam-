# പുടവനാട് പഞ്ചാംഗം 2027 - ഓഫ്‌ലൈൻ ആൻഡ്രോയിഡ് ആപ്പ്

Capacitor 8 ഉപയോഗിച്ച് പൂർണ്ണമായും **ഓഫ്‌ലൈനായി പ്രവർത്തിക്കുന്ന** Android ആപ്പായി ക്രമീകരിച്ച പ്രോജക്ട്.

## ഫോൾഡർ ഘടന
- `www/` — ആപ്പിൻ്റെ പേജ് (`index.html`), ഇൻട്രോ വീഡിയോ (`intro.mp4`)
- `assets/` — ആപ്പ് ഐക്കണും സ്പ്ലാഷ് ചിത്രങ്ങളും (1024×1024 ഐക്കണുകൾ, 2732×2732 സ്പ്ലാഷ്)
- `android/` — Capacitor ജനറേറ്റ് ചെയ്ത നേറ്റീവ് Android പ്രോജക്ട് (ഐക്കണുകളും സ്പ്ലാഷ് സ്ക്രീനുകളും ഉൾപ്പെടെ)
- `.github/workflows/build-android.yml` — GitHub Actions വഴി ഓട്ടോമാറ്റിക്കായി APK ബിൽഡ് ചെയ്യുന്ന workflow
- `capacitor.config.json` — ആപ്പിൻ്റെ പേരും ഐഡിയും (`com.putavanad.panchangam`)
- `play-store-icon-512.png` — പ്ലേ സ്റ്റോറിനുള്ള 512×512 ഐക്കൺ

## ഓഫ്‌ലൈൻ ക്രമീകരണങ്ങൾ
- എല്ലാ കലണ്ടർ വിവരങ്ങളും (നക്ഷത്രം, തിഥി, ഉത്സവങ്ങൾ, ഫോൺ നമ്പറുകൾ), ചിത്രങ്ങളും, `intro.mp4` വീഡിയോയും APK-യ്ക്കുള്ളിൽ തന്നെയാണ് ഉള്ളത്.
- ബാഹ്യ CDN-കളോ ഓൺലൈൻ ഫോണ്ടുകളോ ഉപയോഗിക്കുന്നില്ല (`Noto Sans Malayalam` സിസ്റ്റം ഫോണ്ട് ഉപയോഗിക്കുന്നു).
- `AndroidManifest.xml`-ൽ `INTERNET` permission ഒഴിവാക്കിയിട്ടുണ്ട് (പൂർണ്ണമായും ഓഫ്‌ലൈൻ ആപ്പ്).
- ഫോൺ നമ്പറുകൾ (`tel:`) ഡയലറിലും, ലൊക്കേഷൻ ലിങ്കുകൾ Google Maps-ലും തുറക്കാൻ Android 11+ `<queries>` ചേർത്തിട്ടുണ്ട്.
- ഉപയോക്താവ് ചേർക്കുന്ന "എൻ്റെ ദിവസങ്ങൾ" ഫോണിൻ്റെ `localStorage`-ൽ ഓഫ്‌ലൈനായി സൂക്ഷിക്കുന്നു.
- Android Back ബട്ടൺ അമർത്തുമ്പോൾ ആപ്പ് ഉടൻ അടയുന്നതിന് പകരം സ്പ്ലാഷ് ഒഴിവാക്കാനോ മാസ കലണ്ടറിലേക്ക് മടങ്ങാനോ ക്രമീകരിച്ചിട്ടുണ്ട്.

## GitHub Actions വഴി APK ഡൗൺലോഡ് ചെയ്യാൻ
1. കോഡ് `main` ബ്രാഞ്ചിലേക്ക് push ചെയ്യുമ്പോൾ (അല്ലെങ്കിൽ **Actions** ടാബിൽ **Build Android APK** → **Run workflow** ക്ലിക്ക് ചെയ്യുമ്പോൾ) APK ഓട്ടോമാറ്റിക്കായി ബിൽഡ് ആകും.
2. ബിൽഡ് പൂർത്തിയായാൽ ആ workflow run തുറന്ന് താഴെയുള്ള **Artifacts** ഭാഗത്ത് നിന്ന് **`pudavanadu-panchangam-debug-apk`** ഡൗൺലോഡ് ചെയ്ത് extract ചെയ്യുക.
3. ലഭിക്കുന്ന `pudavanadu-panchangam-debug.apk` ഫോണിൽ നേരിട്ട് ഇൻസ്റ്റാൾ ചെയ്യാം.

### പ്ലേ സ്റ്റോറിനായി Signed Release APK / AAB വേണമെങ്കിൽ
റെപ്പോസിറ്ററിയുടെ **Settings → Secrets and variables → Actions** എന്നിവിടങ്ങളിൽ താഴെ പറയുന്ന 4 Secrets ചേർത്താൽ, workflow ഓട്ടോമാറ്റിക്കായി signed Release APK-യും Play Store `.aab` ഫയലും കൂടി നിർമ്മിച്ച് Artifacts-ൽ നൽകും:
- `ANDROID_KEYSTORE_BASE64` — keystore ഫയലിൻ്റെ base64 (`base64 -w 0 release.keystore`)
- `ANDROID_KEYSTORE_PASSWORD` — keystore പാസ്‌വേഡ്
- `ANDROID_KEY_ALIAS` — key alias
- `ANDROID_KEY_PASSWORD` — key പാസ്‌വേഡ്

## കമ്പ്യൂട്ടറിൽ ബിൽഡ് ചെയ്യാനുള്ള കമാൻഡുകൾ
1. Node.js 22+ ഇൻസ്റ്റാൾ ചെയ്യുക: https://nodejs.org
2. Java 21 ഉം Android Studio-യും ഇൻസ്റ്റാൾ ചെയ്യുക: https://developer.android.com/studio
3. ടെർമിനലിൽ:
```bash
npm ci
npx cap sync android
npx cap open android
```
(ഐക്കണോ സ്പ്ലാഷോ മാറ്റിയാൽ `npm run cap:assets` റൺ ചെയ്യുക.)

## ശ്രദ്ധിക്കുക
- `appId` (`com.putavanad.panchangam`) പ്ലേ സ്റ്റോറിൽ ഒരിക്കൽ അപ്ലോഡ് ചെയ്താൽ പിന്നെ മാറ്റാൻ പറ്റില്ല.
- വേറെ പേര് വേണമെങ്കിൽ അപ്ലോഡ് ചെയ്യും മുൻപ് `capacitor.config.json` ലും `android/app/build.gradle`-ലും മാറ്റുക.
- Signing keystore ഫയലും പാസ്‌വേഡും സുരക്ഷിതമായി സൂക്ഷിക്കുക; നഷ്ടപ്പെട്ടാൽ ആപ്പ് അപ്ഡേറ്റ് ചെയ്യാൻ പറ്റില്ല.
