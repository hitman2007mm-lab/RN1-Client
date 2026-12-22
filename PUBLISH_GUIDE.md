# دليل نشر RN1 Client للاعبين

## 1. بناء ملف المود (.jar) تلقائياً بدون تثبيت Gradle على جهازك
1. ارفع مجلد `Rn1-Client` إلى مستودع (Repository) على **GitHub**.
2. افتح تبويب **Actions** في GitHub، ثم اختر **Build RN1 Client Fabric Mod** واضغط **Run workflow**.
3. بعد اكتمال البناء (حوالي دقيقتين)، ستجد ملف **`rn1-client-mod-10.0.0.jar`** جاهزاً للتحميل من قسم **Artifacts**.

## 2. تحويل اللانشر إلى ملف تثبيت `RN1-Client-Setup.exe`
1. افتح الـ Terminal داخل مجلد `Rn1-Client`.
2. نفّذ الأوامر التالية:
   ```bash
   npm install
   npm run dist
   ```
3. ستجد ملف **`RN1-Client-Setup-10.0.0.exe`** داخل مجلد `dist/` جاهزاً للنشر مباشرة للاعبين.
