<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Список справ CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Що це таке

Повнофункціональний Java-менеджер списку справ без залежностей, який можна використовувати як у терміналі, так і через настільний графічний інтерфейс. Додавайте, переглядайте, розставляйте пріоритети, плануйте, редагуйте, завершуйте та видаляйте завдання — вони автоматично (і атомарно) зберігаються між запусками, а CLI та GUI використовують один і той самий файл завдань.

<details>
<summary><b>Знімки екрана</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Головний екран (світла тема)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Головний екран (темна тема)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Головний екран (світла тема)</sub></td>
    <td align="center"><sub>Головний екран (темна тема)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Додавання завдання"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Редагування завдання"></td>
  </tr>
  <tr>
    <td align="center"><sub>Додавання завдання</sub></td>
    <td align="center"><sub>Редагування завдання</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Завдання виконано" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Завдання виконано</sub></td>
  </tr>
</table>

</details>

## Можливості

- Постійне, атомарно записуване сховище (`~/.todo-cli/tasks.csv`)
- Пріоритети, терміни виконання, фільтрація та сортування
- Повне редагування: перейменування, зміна пріоритету, перенесення терміну, очищення терміну
- Вивід з урахуванням TTY (кольорова таблиця в інтерактивному режимі, звичайний текст при перенаправленні/конвеєрі) і прапорець `--json` для скриптів
- Підтримка stdin для масового додавання завдань
- Настільний GUI (`todo gui`) у стилі Material Design 2, побудований на Swing, зі світлою, темною та системною темами й модульною структурою `src/gui/` — див. [docs/gui.md](../gui.md)
- Швидкий запуск без залежностей (лише стандартна бібліотека Java)

## Вимоги

- JDK 16 або новіша версія.

## Швидкий старт

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Без `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Після встановлення (або через `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Встановлення з готового релізу

Як альтернативу збірці з вихідного коду, пакет релізу можна завантажити зі [сторінки Releases](../../releases). Для цього потрібне лише середовище виконання Java 16+ у `PATH` (JVM не включено):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Для встановлення, яке взагалі не потребує налаштування Java, кожен реліз також містить нативний інсталятор із власним вбудованим середовищем виконання — `.exe` (Windows), `.pkg` (macOS) або `.deb` (Linux) — кожен являє собою покрокове встановлення з етапом прийняття ліцензії.

Повний опис обох варіантів (включно з примітками щодо кожної ОС для нативних інсталяторів) і того, як супровідники випускають реліз, див. у [docs/releasing.md](../releasing.md).

## Документація

Повний довідник команд, прапорців, режимів виводу (включно з `--json`), формату файлу на диску, кодів завершення та структури проєкту дивіться в [`docs/readme.md`](../readme.md).

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | **Українська** | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Автор: Rajkumar A

</div>
