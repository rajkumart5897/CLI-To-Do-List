<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>فهرست کارهای CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## این برنامه چیست

یک مدیر کارهای جاوایی کامل و بدون وابستگی که هم از طریق ترمینال و هم از طریق رابط گرافیکی دسکتاپ قابل استفاده است. کارها را اضافه، فهرست، اولویت‌بندی، زمان‌بندی، ویرایش، تکمیل و حذف کنید؛ کارهای شما به‌صورت خودکار (و اتمیک) بین اجراها ذخیره می‌شوند — CLI و رابط گرافیکی یک فایل کار مشترک دارند.

<details>
<summary><b>تصاویر صفحه</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="صفحه اصلی (روشن)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="صفحه اصلی (تیره)"></td>
  </tr>
  <tr>
    <td align="center"><sub>صفحه اصلی (روشن)</sub></td>
    <td align="center"><sub>صفحه اصلی (تیره)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="افزودن کار"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="ویرایش کار"></td>
  </tr>
  <tr>
    <td align="center"><sub>افزودن کار</sub></td>
    <td align="center"><sub>ویرایش کار</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="کار انجام شد" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>کار انجام شد</sub></td>
  </tr>
</table>

</details>

## ویژگی‌ها

- ذخیره‌سازی پایدار و نوشته‌شده به‌صورت اتمیک (`~/.todo-cli/tasks.csv`)
- اولویت‌ها، مهلت‌ها، فیلتر کردن و مرتب‌سازی
- ویرایش کامل: تغییر نام، تغییر اولویت، تغییر زمان‌بندی، پاک کردن مهلت
- خروجی آگاه از TTY (جدول رنگی در حالت تعاملی، متن ساده هنگام هدایت/پایپ) به‌همراه پرچم `--json` برای اسکریپت‌نویسی
- پشتیبانی از ورودی استاندارد برای افزودن دسته‌ای کارها
- یک رابط گرافیکی دسکتاپ (`todo gui`) مطابق با Material Design 2، ساخته‌شده با Swing، با تم‌های روشن، تیره و پیرو سیستم و ساختار ماژولار `src/gui/` — به [docs/gui.md](../gui.md) مراجعه کنید
- راه‌اندازی سریع و بدون وابستگی (فقط کتابخانه استاندارد جاوا)

## پیش‌نیازها

- JDK نسخه ۱۶ یا جدیدتر.

## شروع سریع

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

پس از نصب (یا از طریق `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## نصب یک نسخه منتشرشده

به‌عنوان جایگزینی برای ساخت از کد منبع، می‌توان یک بسته نسخه را از [صفحه Releases](../../releases) دانلود کرد. این بسته فقط به محیط اجرای Java 16+ روی `PATH` نیاز دارد (هیچ JVM‌ای همراهش نیست):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

برای نصبی که اصلاً نیازی به تنظیم جاوا ندارد، هر نسخه همچنین یک نصب‌کنندهٔ بومی همراه با محیط اجرای درون‌ساخت خودش دارد — `.exe` (ویندوز)، `.pkg` (مک) یا `.deb` (لینوکس) — که هرکدام نصبی راهنمایی‌شده همراه با مرحلهٔ پذیرش مجوز است.

برای راهنمای کامل هر دو گزینه (شامل نکات مخصوص هر سیستم‌عامل دربارهٔ نصب‌کننده‌های بومی) و نحوهٔ انتشار نسخه توسط نگهدارندگان پروژه، به [docs/releasing.md](../releasing.md) مراجعه کنید.

## مستندات

برای مرجع کامل دستورات، پرچم‌ها، حالت‌های خروجی (از جمله `--json`)، قالب فایل روی دیسک، کدهای خروج و ساختار پروژه به [`docs/readme.md`](../readme.md) مراجعه کنید.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | **فارسی** | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

ساخته‌شده توسط Rajkumar A

</div>
