<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Lista Zadań CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Co to jest

W pełni funkcjonalny, pozbawiony zależności menedżer zadań napisany w Javie, dostępny zarówno z terminala, jak i poprzez graficzny interfejs desktopowy. Dodawaj, wyświetlaj, nadawaj priorytety, planuj, edytuj, oznaczaj jako wykonane i usuwaj zadania — Twoje zadania są zapisywane automatycznie (i atomowo) pomiędzy uruchomieniami, a CLI i GUI współdzielą ten sam plik zadań.

<details>
<summary><b>Zrzuty ekranu</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Ekran główny (jasny)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Ekran główny (ciemny)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Ekran główny (jasny)</sub></td>
    <td align="center"><sub>Ekran główny (ciemny)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Dodawanie zadania"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Edycja zadania"></td>
  </tr>
  <tr>
    <td align="center"><sub>Dodawanie zadania</sub></td>
    <td align="center"><sub>Edycja zadania</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Zadanie ukończone" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Zadanie ukończone</sub></td>
  </tr>
</table>

</details>

## Funkcje

- Trwałe, atomowo zapisywane przechowywanie danych (`~/.todo-cli/tasks.csv`)
- Priorytety, terminy, filtrowanie i sortowanie
- Pełna edycja: zmiana nazwy, zmiana priorytetu, zmiana terminu, usunięcie terminu
- Wyjście świadome TTY (kolorowa tabela w trybie interaktywnym, zwykły tekst przy przekierowaniu/potoku) oraz flaga `--json` do skryptów
- Obsługa stdin do masowego dodawania zadań
- Graficzny interfejs desktopowy (`todo gui`) zgodny z Material Design 2, zbudowany na Swing, z motywami jasnym, ciemnym i zgodnym z systemem oraz modułową strukturą `src/gui/` — zob. [docs/gui.md](../gui.md)
- Szybki start bez zależności (tylko standardowa biblioteka Javy)

## Wymagania

- JDK 16 lub nowszy.

## Szybki start

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Bez `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Po instalacji (lub przez `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Instalacja z gotowego wydania

Jako alternatywę dla budowania ze źródeł, można pobrać paczkę wydania ze [strony Releases](../../releases). Wymaga ona jedynie środowiska uruchomieniowego Java 16+ w `PATH` (JVM nie jest dołączone):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Dla instalacji niewymagającej żadnej konfiguracji Javy, każde wydanie zawiera także natywny instalator z własnym wbudowanym środowiskiem uruchomieniowym — `.exe` (Windows), `.pkg` (macOS) lub `.deb` (Linux) — każdy jako prowadzona instalacja z krokiem akceptacji licencji.

Zobacz [docs/releasing.md](../releasing.md), aby poznać pełny opis obu opcji (w tym uwagi dotyczące poszczególnych systemów operacyjnych dla instalatorów natywnych) oraz sposób, w jaki maintainerzy wydają nową wersję.

## Dokumentacja

Pełne odniesienie do poleceń, flag, trybów wyjścia (w tym `--json`), formatu pliku na dysku, kodów wyjścia i struktury projektu znajdziesz w [`docs/readme.md`](../readme.md).

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | **Polski** | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Stworzone przez Rajkumar A

</div>
