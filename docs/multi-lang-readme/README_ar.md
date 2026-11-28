<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>قائمة المهام CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## ما هذا البرنامج

مدير مهام مكتوب بلغة Java، كامل الميزات وخالٍ من أي اعتماديات خارجية، يمكن استخدامه من الطرفية (Terminal) أو عبر واجهة رسومية لسطح المكتب. أضف المهام، اعرضها، رتّب أولوياتها، حدد مواعيدها، عدّلها، أكملها، واحذفها، مع حفظ تلقائي (وذري) لمهامك بين كل تشغيل وآخر — وتشترك الواجهة النصية والرسومية في نفس ملف المهام.

<details>
<summary><b>لقطات الشاشة</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="الشاشة الرئيسية (فاتح)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="الشاشة الرئيسية (داكن)"></td>
  </tr>
  <tr>
    <td align="center"><sub>الشاشة الرئيسية (فاتح)</sub></td>
    <td align="center"><sub>الشاشة الرئيسية (داكن)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="إضافة مهمة"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="تعديل مهمة"></td>
  </tr>
  <tr>
    <td align="center"><sub>إضافة مهمة</sub></td>
    <td align="center"><sub>تعديل مهمة</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="اكتملت المهمة" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>اكتملت المهمة</sub></td>
  </tr>
</table>

</details>

## الميزات

- تخزين دائم يُكتب بشكل ذري (`~/.todo-cli/tasks.csv`)
- أولويات، مواعيد استحقاق، تصفية وفرز
- تعديل كامل: إعادة التسمية، تغيير الأولوية، إعادة الجدولة، مسح تاريخ الاستحقاق
- إخراج يراعي نوع الطرفية (جدول ملوّن في الوضع التفاعلي، ونص عادي عند إعادة التوجيه أو الأنابيب) بالإضافة إلى خيار `--json` للبرمجة النصية
- دعم الإدخال القياسي (stdin) لإضافة مهام متعددة دفعة واحدة
- واجهة رسومية لسطح المكتب (`todo gui`) تتبع Material Design 2، مبنية باستخدام Swing، مع سمات فاتحة وداكنة وتتبع النظام، وبنية معيارية ضمن `src/gui/` — راجع [docs/gui.md](../gui.md)
- بدء تشغيل سريع وخالٍ من الاعتماديات (مكتبة Java القياسية فقط)

## المتطلبات

- JDK 16 أو أحدث.

## البدء السريع

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

بدون `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

بعد التثبيت (أو عبر `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## تثبيت إصدار جاهز

كبديل عن البناء من المصدر، يمكن تنزيل حزمة إصدار جاهزة من [صفحة الإصدارات](../../releases). لا يلزم سوى بيئة تشغيل Java 16 أو أحدث على `PATH` (لا يتم تضمين أي JVM):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

لتثبيت لا يتطلب إعداد جافا على الإطلاق، يرفق كل إصدار أيضًا مثبتًا أصليًا يضم بيئة تشغيله الخاصة به — `.exe` (ويندوز)، أو `.pkg` (ماك)، أو `.deb` (لينكس) — وكل منها تثبيت موجَّه يتضمن خطوة للموافقة على الترخيص.

راجع [docs/releasing.md](../releasing.md) للاطلاع على الشرح الكامل لكلا الخيارين (بما في ذلك ملاحظات خاصة بكل نظام تشغيل حول المثبتات الأصلية) وكيفية قيام القائمين على المشروع بإصدار نسخة جديدة.

## التوثيق

راجع [`docs/readme.md`](../readme.md) للحصول على المرجع الكامل للأوامر، والخيارات، وأوضاع الإخراج (بما في ذلك `--json`)، وتنسيق الملف على القرص، ورموز الخروج، وبنية المشروع.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | **العربية** | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

من إعداد Rajkumar A

</div>
