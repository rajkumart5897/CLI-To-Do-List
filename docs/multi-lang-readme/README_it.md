<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Lista di Cose da Fare CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Cos'è

Un gestore di attività Java completo e privo di dipendenze, utilizzabile sia dal terminale sia tramite una GUI desktop. Aggiungi, elenca, assegna priorità, pianifica, modifica, completa e rimuovi le attività, con il salvataggio automatico (e atomico) tra un'esecuzione e l'altra — la CLI e la GUI condividono lo stesso file delle attività.

<details>
<summary><b>Screenshot</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Schermata principale (Chiaro)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Schermata principale (Scuro)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Schermata principale (Chiaro)</sub></td>
    <td align="center"><sub>Schermata principale (Scuro)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Aggiungi attività"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Modifica attività"></td>
  </tr>
  <tr>
    <td align="center"><sub>Aggiungi attività</sub></td>
    <td align="center"><sub>Modifica attività</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Attività completata" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Attività completata</sub></td>
  </tr>
</table>

</details>

## Caratteristiche

- Archiviazione persistente, scritta in modo atomico (`~/.todo-cli/tasks.csv`)
- Priorità, scadenze, filtri e ordinamento
- Modifica completa: rinomina, cambia priorità, riprogramma, cancella una scadenza
- Output consapevole del TTY (tabella colorata in modo interattivo, testo semplice quando reindirizzato/in pipe) più un flag `--json` per lo scripting
- Supporto stdin per aggiungere attività in blocco
- Una GUI desktop (`todo gui`) conforme a Material Design 2, costruita su Swing, con temi chiaro, scuro e di sistema e una struttura modulare `src/gui/` — vedi [docs/gui.md](../gui.md)
- Avvio rapido e privo di dipendenze (solo libreria standard di Java)

## Requisiti

- JDK 16 o successivo.

## Avvio rapido

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Senza `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Una volta installato (oppure tramite `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Installare una release

In alternativa alla compilazione dal codice sorgente, è possibile scaricare un pacchetto di release dalla [pagina Releases](../../releases). Richiede solo un runtime Java 16+ nel `PATH` (nessuna JVM è inclusa):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Per un'installazione che non richiede alcuna configurazione di Java, ogni release include anche un installer nativo con un proprio runtime integrato — `.exe` (Windows), `.pkg` (macOS) o `.deb` (Linux) — ciascuno con un'installazione guidata e un passaggio di accettazione della licenza.

Consulta [docs/releasing.md](../releasing.md) per la guida completa a entrambe le opzioni (incluse note specifiche per ogni sistema operativo sugli installer nativi) e su come i maintainer pubblicano una release.

## Documentazione

Consulta [`docs/readme.md`](../readme.md) per il riferimento completo ai comandi, ai flag, alle modalità di output (incluso `--json`), al formato del file su disco, ai codici di uscita e alla struttura del progetto.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | **Italiano** | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Creato da Rajkumar A

</div>
