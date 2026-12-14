# نديم (Nadeem) - تطبيق تواصل اجتماعي بالهوية التركوازية

مشروع أندرويد متكامل ومراجع يضم:
- شاشة تسجيل الدخول (`LoginActivity`) وشاشة إنشاء حساب جديد (`RegisterActivity`)
- الشاشة الرئيسية وإضافة المنشورات والتفاعل معها (`MainActivity`)
- شاشة الملف الشخصي (`ProfileActivity`)
- شاشة الدردشة وإرسال الرسائل (`ChatActivity`)
- شاشة الإعدادات بكافة تبويباتها مع البحث الفوري (`SettingsActivity`)
- الربط مع Firebase (`FirebaseRepository`)
- سير عمل بناء ملف APK تلقائياً عبر GitHub Actions (`.github/workflows/build_apk.yml`)

ملاحظة: ضع ملف `google-services.json` الخاص بمشروعك على Firebase داخل مجلد `app/` قبل بناء النسخة النهائية.
