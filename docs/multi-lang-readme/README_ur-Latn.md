<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI To-Do List</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Yeh Kya Hai

Ek mukammal features wali, bagair kisi dependency ke Java task manager, jo terminal se ya desktop GUI ke zariye istemal ki ja sakti hai. Tasks add karein, list karein, priority dein, schedule karein, edit karein, complete karein aur remove karein — aapke tasks har run ke darmiyan automatically (aur atomically) save ho jaate hain, aur CLI aur GUI ek hi task file share karte hain.

<details>
<summary><b>Screenshots</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Home Page (Light)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Home Page (Dark)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Home Page (Light)</sub></td>
    <td align="center"><sub>Home Page (Dark)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Task Add Karna"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Task Edit Karna"></td>
  </tr>
  <tr>
    <td align="center"><sub>Task Add Karna</sub></td>
    <td align="center"><sub>Task Edit Karna</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Task Mukammal" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Task Mukammal</sub></td>
  </tr>
</table>

</details>

## Features

- Persistent, atomically likhi jaane wali storage (`~/.todo-cli/tasks.csv`)
- Priorities, due dates, filtering aur sorting
- Mukammal editing: rename, priority badalna, reschedule karna, due date clear karna
- TTY-aware output (interactive mein colored table, pipe/redirect hone par plain text) aur scripting ke liye `--json` flag
- Bulk mein tasks add karne ke liye stdin support
- Material Design 2 follow karne wala desktop GUI (`todo gui`), Swing par bana hua, light, dark aur system follow karne wale themes ke saath, aur modular `src/gui/` structure — [docs/gui.md](../gui.md) dekhein
- Fast, dependency-free startup (sirf Java standard library)

## Requirements

- JDK 16 ya usse naya.

## Quick Start

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

`make` ke baghair:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Install hone ke baad (ya `java -cp build Main ...` ke zariye):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Installing a Release

Source code se build karne ke badle, ek release bundle [Releases page](../../releases) se download kiya ja sakta hai. Isay sirf `PATH` par Java 16+ runtime chahiye (koi JVM shamil nahi hai):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Aisi installation ke liye jisay Java ki koi bhi setup na chahiye ho, har release ke saath apne bundled runtime wala ek native installer bhi milta hai — `.exe` (Windows), `.pkg` (macOS), ya `.deb` (Linux) — har ek guided installation hai jis mein license accept karne ka step shamil hai.

Dono options ki poori walkthrough (har OS ke native installers ke baare mein alag notes samet) aur maintainers release kaise banate hain, iske liye [docs/releasing.md](../releasing.md) dekhein.

## Documentation

Mukammal command reference, flags, output modes (`--json` samet), disk par file format, exit codes aur project layout ke liye [`docs/readme.md`](../readme.md) dekhein.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | **Roman Urdu** | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Rajkumar A ne banaya

</div>
