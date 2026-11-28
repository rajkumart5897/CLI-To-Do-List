<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Список дел CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Что это

Полнофункциональный Java-менеджер списка задач без зависимостей, который можно использовать как из терминала, так и через настольный графический интерфейс. Добавляйте, просматривайте, расставляйте приоритеты, планируйте, редактируйте, завершайте и удаляйте задачи — они автоматически (и атомарно) сохраняются между запусками, а CLI и GUI используют один и тот же файл задач.

<details>
<summary><b>Скриншоты</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Главный экран (светлая тема)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Главный экран (тёмная тема)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Главный экран (светлая тема)</sub></td>
    <td align="center"><sub>Главный экран (тёмная тема)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Добавление задачи"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Редактирование задачи"></td>
  </tr>
  <tr>
    <td align="center"><sub>Добавление задачи</sub></td>
    <td align="center"><sub>Редактирование задачи</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Задача выполнена" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Задача выполнена</sub></td>
  </tr>
</table>

</details>

## Возможности

- Постоянное, атомарно записываемое хранилище (`~/.todo-cli/tasks.csv`)
- Приоритеты, сроки выполнения, фильтрация и сортировка
- Полное редактирование: переименование, изменение приоритета, перенос срока, очистка срока
- Вывод с учётом TTY (цветная таблица в интерактивном режиме, обычный текст при перенаправлении/конвейере) и флаг `--json` для скриптов
- Поддержка stdin для массового добавления задач
- Настольный GUI (`todo gui`) в стиле Material Design 2, построенный на Swing, со светлой, тёмной и системной темами и модульной структурой `src/gui/` — см. [docs/gui.md](../gui.md)
- Быстрый запуск без зависимостей (только стандартная библиотека Java)

## Требования

- JDK 16 или новее.

## Быстрый старт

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

После установки (или через `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Установка из готового релиза

В качестве альтернативы сборке из исходного кода можно скачать пакет релиза со [страницы Releases](../../releases). Для этого нужна только среда выполнения Java 16+ в `PATH` (JVM не включена):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Для установки, вообще не требующей настройки Java, к каждому релизу также прилагается нативный установщик с собственной встроенной средой выполнения — `.exe` (Windows), `.pkg` (macOS) или `.deb` (Linux) — каждый представляет собой пошаговую установку с этапом принятия лицензии.

Полное описание обоих вариантов (включая особенности для каждой ОС в отношении нативных установщиков), а также то, как мейнтейнеры выпускают релиз, см. в [docs/releasing.md](../releasing.md).

## Документация

Полный справочник по командам, флагам, режимам вывода (включая `--json`), формату файла на диске, кодам завершения и структуре проекта см. в [`docs/readme.md`](../readme.md).

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | **Русский** | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Автор: Rajkumar A

</div>
