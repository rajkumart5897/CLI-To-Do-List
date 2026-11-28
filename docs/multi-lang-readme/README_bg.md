<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI Списък със Задачи</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Какво представлява

Напълно функционален, без зависимости Java мениджър на задачи, който може да се използва както от терминала, така и чрез настолен графичен интерфейс. Добавяйте, изброявайте, приоритизирайте, планирайте, редактирайте, завършвайте и премахвайте задачи, като вашите задачи се запазват автоматично (и атомарно) между стартиранията — CLI и GUI споделят един и същ файл със задачи.

<details>
<summary><b>Екранни снимки</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Начален екран (светъл)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Начален екран (тъмен)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Начален екран (светъл)</sub></td>
    <td align="center"><sub>Начален екран (тъмен)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Добавяне на задача"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Редактиране на задача"></td>
  </tr>
  <tr>
    <td align="center"><sub>Добавяне на задача</sub></td>
    <td align="center"><sub>Редактиране на задача</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Задачата е изпълнена" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Задачата е изпълнена</sub></td>
  </tr>
</table>

</details>

## Възможности

- Постоянно, атомарно записвано съхранение (`~/.todo-cli/tasks.csv`)
- Приоритети, крайни срокове, филтриране и сортиране
- Пълно редактиране: преименуване, промяна на приоритета, преразпределяне на срока, изчистване на краен срок
- Изход, съобразен с TTY (цветна таблица в интерактивен режим, обикновен текст при пренасочване/канал) плюс флаг `--json` за скриптове
- Поддръжка на stdin за масово добавяне на задачи
- Настолен GUI (`todo gui`), следващ Material Design 2, изграден с Swing, със светла, тъмна и системна тема и модулна структура `src/gui/` — вижте [docs/gui.md](../gui.md)
- Бързо, без зависимости стартиране (само стандартната библиотека на Java)

## Изисквания

- JDK 16 или по-нова версия.

## Бърз старт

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

След инсталиране (или чрез `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Инсталиране от готово издание

Като алтернатива на компилирането от изходния код, пакет с издание може да бъде изтеглен от [страницата с издания](../../releases). Необходима е само среда за изпълнение Java 16+ в `PATH` (не се включва JVM):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

За инсталация, която изобщо не изисква настройка на Java, всяко издание включва и инсталатор, съдържащ собствена вградена среда за изпълнение — `.exe` (Windows), `.pkg` (macOS) или `.deb` (Linux) — всеки с управлявана инсталация и стъпка за приемане на лиценза.

Вижте [docs/releasing.md](../releasing.md) за пълно описание на двата варианта (включително бележки за всяка операционна система относно инсталаторите) и как поддържащите издават нова версия.

## Документация

Вижте [`docs/readme.md`](../readme.md) за пълния справочник на командите, флаговете, режимите на изход (включително `--json`), формата на файла на диска, кодовете за изход и структурата на проекта.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | **Български** | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Създадено от Rajkumar A

</div>
