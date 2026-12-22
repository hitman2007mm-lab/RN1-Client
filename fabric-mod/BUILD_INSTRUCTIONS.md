# RN1 Client — Fabric Mod (1.21.11)

## طريقة بناء ملف `.jar` في VS Code أو IntelliJ IDEA

1. تأكد من تثبيت **JDK 21** على جهازك.
2. فك الضغط عن هذا المجلد وافتحه في **VS Code** أو **IntelliJ IDEA**.
3. افتح الـ Terminal داخل المجلد ونفّذ الأمر:
   ```bash
   gradle build
   ```
   *(أو استخدم `./gradlew build` إذا كان لديك Gradle Wrapper)*
4. بعد اكتمال البناء، ستجد ملف المود الجاهز داخل المسار:
   `build/libs/rn1-client-mod-10.0.0.jar`
5. انسخ ملف الـ `.jar` إلى مجلد مودات اللانشر:
   `%APPDATA%\.rn1client\mods`
6. شغّل اللعبة واضغط **Right Shift** لفتح قائمة RN1 البنفسجية، و **G** لتبديل Fullbright.
