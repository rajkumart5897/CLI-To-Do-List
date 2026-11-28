<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Listă de Sarcini CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Ce este

Un manager de sarcini Java complet, fără dependențe, utilizabil fie din terminal, fie printr-o interfață grafică desktop. Adaugă, listează, prioritizează, programează, editează, finalizează și elimină sarcini, cu salvarea automată (și atomică) a sarcinilor între execuții — CLI-ul și GUI-ul partajează același fișier de sarcini.

<details>
<summary><b>Capturi de ecran</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Pagina principală (Luminos)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Pagina principală (Întunecat)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Pagina principală (Luminos)</sub></td>
    <td align="center"><sub>Pagina principală (Întunecat)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Adaugă sarcină"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Editează sarcină"></td>
  </tr>
  <tr>
    <td align="center"><sub>Adaugă sarcină</sub></td>
    <td align="center"><sub>Editează sarcină</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Sarcină finalizată" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Sarcină finalizată</sub></td>
  </tr>
</table>

</details>

## Funcționalități

- Stocare persistentă, scrisă atomic (`~/.todo-cli/tasks.csv`)
- Priorități, date limită, filtrare și sortare
- Editare completă: redenumire, schimbarea priorității, reprogramare, ștergerea unei date limită
- Ieșire conștientă de TTY (tabel colorat în mod interactiv, text simplu la redirecționare/pipe) plus un flag `--json` pentru scripting
- Suport stdin pentru adăugarea sarcinilor în masă
- O interfață grafică desktop (`todo gui`) conform Material Design 2, construită pe Swing, cu teme luminoasă, întunecată și care urmează sistemul, și o structură modulară `src/gui/` — vezi [docs/gui.md](../gui.md)
- Pornire rapidă, fără dependențe (doar biblioteca standard Java)

## Cerințe

- JDK 16 sau mai nou.

## Start rapid

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Fără `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

După instalare (sau prin `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Instalarea unei versiuni publicate

Ca alternativă la compilarea din sursă, un pachet de versiune poate fi descărcat din [pagina Releases](../../releases). Este nevoie doar de un runtime Java 16+ în `PATH` (nu este inclus niciun JVM):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Pentru o instalare care nu necesită deloc configurarea Java, fiecare versiune include și un program de instalare nativ cu propriul runtime inclus — `.exe` (Windows), `.pkg` (macOS) sau `.deb` (Linux) — fiecare fiind o instalare ghidată cu un pas de acceptare a licenței.

Consultați [docs/releasing.md](../releasing.md) pentru explicația completă a ambelor opțiuni (inclusiv note specifice fiecărui sistem de operare pentru instalatoarele native) și modul în care responsabilii proiectului publică o versiune.

## Documentație

Consultă [`docs/readme.md`](../readme.md) pentru referința completă a comenzilor, flag-urilor, modurilor de ieșire (inclusiv `--json`), formatul fișierului de pe disc, codurile de ieșire și structura proiectului.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | **Română** | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Creat de Rajkumar A

</div>
