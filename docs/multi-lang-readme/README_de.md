<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI To-Do-Liste</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Was es ist

Ein voll ausgestatteter, abhängigkeitsfreier Java-Aufgabenmanager, der sowohl im Terminal als auch über eine Desktop-GUI genutzt werden kann. Aufgaben hinzufügen, auflisten, priorisieren, terminieren, bearbeiten, abschließen und entfernen – Ihre Aufgaben werden automatisch (und atomar) zwischen den Ausführungen gespeichert, wobei CLI und GUI dieselbe Aufgabendatei verwenden.

<details>
<summary><b>Screenshots</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Startseite (Hell)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Startseite (Dunkel)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Startseite (Hell)</sub></td>
    <td align="center"><sub>Startseite (Dunkel)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Aufgabe hinzufügen"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Aufgabe bearbeiten"></td>
  </tr>
  <tr>
    <td align="center"><sub>Aufgabe hinzufügen</sub></td>
    <td align="center"><sub>Aufgabe bearbeiten</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Aufgabe erledigt" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Aufgabe erledigt</sub></td>
  </tr>
</table>

</details>

## Funktionen

- Dauerhafter, atomar geschriebener Speicher (`~/.todo-cli/tasks.csv`)
- Prioritäten, Fälligkeitsdaten, Filtern und Sortieren
- Vollständige Bearbeitung: Umbenennen, Priorität ändern, neu terminieren, Fälligkeitsdatum löschen
- TTY-bewusste Ausgabe (farbige Tabelle im interaktiven Modus, einfacher Text bei Pipes/Umleitungen) sowie ein `--json`-Flag für Skripte
- Unterstützung von stdin zum massenhaften Hinzufügen von Aufgaben
- Eine Desktop-GUI (`todo gui`) nach Material Design 2, gebaut mit Swing, mit hellem, dunklem und systemfolgendem Theme sowie einer modularen `src/gui/`-Struktur — siehe [docs/gui.md](../gui.md)
- Schneller, abhängigkeitsfreier Start (nur Java-Standardbibliothek)

## Voraussetzungen

- JDK 16 oder neuer.

## Schnellstart

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Ohne `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Nach der Installation (oder über `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Ein Release installieren

Als Alternative zum Bauen aus dem Quellcode kann ein Release-Bundle von der [Releases-Seite](../../releases) heruntergeladen werden. Dafür wird lediglich eine Java-16+-Laufzeitumgebung im `PATH` benötigt (keine JVM ist enthalten):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Für eine Installation ganz ohne Java-Einrichtung bringt jedes Release zusätzlich einen nativen Installer mit eigener gebündelter Laufzeitumgebung mit — `.exe` (Windows), `.pkg` (macOS) oder `.deb` (Linux) —, jeweils eine geführte Installation mit einem Lizenzschritt.

Siehe [docs/releasing.md](../releasing.md) für die vollständige Anleitung zu beiden Varianten (einschließlich betriebssystemspezifischer Hinweise zu den nativen Installern) und wie Maintainer ein Release veröffentlichen.

## Dokumentation

Die vollständige Befehlsreferenz, Flags, Ausgabemodi (einschließlich `--json`), das Dateiformat auf der Festplatte, Exit-Codes und die Projektstruktur finden Sie in [`docs/readme.md`](../readme.md).

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | **Deutsch** | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Erstellt von Rajkumar A

</div>
