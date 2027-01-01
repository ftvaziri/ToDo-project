# برنامهٔ مدیریت کارها (ToDo)

برنامهٔ خط فرمان به زبان جاوا با ذخیره‌سازی درون‌حافظه‌ای.
با بسته شدن برنامه، داده‌ها پاک می‌شوند.

## اجرا

پیش‌نیاز: JDK 17 یا بالاتر

- در VS Code: فایل `src/main/java/Main.java` را باز و Run را بزنید.
- با Maven:

```bash
mvn compile
java -cp target/classes Main
```

## ساختار پروژه

```
pom.xml
src/main/java/
  Main.java            راه‌اندازی و اتصال وابستگی‌ها
  model/               مدل‌های دامنه
  cli/                 رابط خط فرمان
  service/             منطق برنامه
  repository/          واسط‌های دسترسی به داده
  repository/memory/   پیاده‌سازی درون‌حافظه‌ای
docs/domain/model/     مدل دامنه
docs/domain/stories/   داستان‌های دامنه
docs/uml/              نمودارهای UML
```