# പുടവനാട് പഞ്ചാംഗം 2027 - ആൻഡ്രോയിഡ് പ്രോജക്ട്

ഈ ഫോൾഡറിൽ ഉള്ളത്:
- www/            ആപ്പിൻ്റെ പേജ് (index.html) + ഇൻട്രോ വീഡിയോ (intro.mp4)
- assets/         ആപ്പ് ഐക്കണും സ്പ്ലാഷ് ചിത്രവും
- capacitor.config.json   ആപ്പിൻ്റെ പേരും ഐഡിയും (appId)
- play-store-icon-512.png പ്ലേ സ്റ്റോറിനുള്ള 512x512 ഐക്കൺ

## ഒറ്റത്തവണ തയ്യാറെടുപ്പ് (കമ്പ്യൂട്ടറിൽ)
1. Node.js (LTS പതിപ്പ്) ഇൻസ്റ്റാൾ ചെയ്യുക:  https://nodejs.org
2. Android Studio ഇൻസ്റ്റാൾ ചെയ്യുക:  https://developer.android.com/studio
   (ആദ്യം തുറക്കുമ്പോൾ വരുന്ന എല്ലാ "Next / Install" ഉം അനുവദിക്കുക)

## ബിൽഡ് ചെയ്യാനുള്ള കമാൻഡുകൾ (ഈ ഫോൾഡറിൽ ടെർമിനൽ തുറന്ന്, ഓരോന്നായി)
    npm install @capacitor/core @capacitor/android
    npm install -D @capacitor/cli @capacitor/assets
    npx cap add android
    npx capacitor-assets generate --android
    npx cap sync android
    npx cap open android

## Android Studio-യിൽ
Build > Generate Signed App Bundle / APK > Android App Bundle > Next
> "Create new..." (കീ ഉണ്ടാക്കുക - ഇതിൻ്റെ ഫയലും പാസ്‌വേഡും സുരക്ഷിതമായി സൂക്ഷിക്കുക, നഷ്ടപ്പെട്ടാൽ ആപ്പ് അപ്ഡേറ്റ് ചെയ്യാൻ പറ്റില്ല)
> release > Finish.  ഉണ്ടാകുന്ന .aab ഫയൽ ആണ് പ്ലേ സ്റ്റോറിൽ അപ്ലോഡ് ചെയ്യേണ്ടത്.

## ശ്രദ്ധിക്കുക
- appId (com.putavanad.panchangam) പ്ലേ സ്റ്റോറിൽ ഒരിക്കൽ അപ്ലോഡ് ചെയ്താൽ പിന്നെ മാറ്റാൻ പറ്റില്ല.
  വേറെ പേര് വേണമെങ്കിൽ അപ്ലോഡ് ചെയ്യും മുൻപ് capacitor.config.json ൽ മാറ്റുക.
