<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Liste de Tâches CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Présentation

Un gestionnaire de tâches en Java complet et sans dépendances, utilisable depuis le terminal ou via une interface graphique de bureau. Ajoutez, listez, priorisez, planifiez, modifiez, terminez et supprimez des tâches ; vos tâches sont sauvegardées automatiquement (et de manière atomique) entre les exécutions — la CLI et la GUI partagent le même fichier de tâches.

<details>
<summary><b>Captures d'écran</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Accueil (Clair)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Accueil (Sombre)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Accueil (Clair)</sub></td>
    <td align="center"><sub>Accueil (Sombre)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Ajouter une tâche"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Modifier une tâche"></td>
  </tr>
  <tr>
    <td align="center"><sub>Ajouter une tâche</sub></td>
    <td align="center"><sub>Modifier une tâche</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Tâche terminée" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Tâche terminée</sub></td>
  </tr>
</table>

</details>

## Fonctionnalités

- Stockage persistant à écriture atomique (`~/.todo-cli/tasks.csv`)
- Priorités, dates d'échéance, filtrage et tri
- Édition complète : renommer, changer la priorité, replanifier, effacer une date d'échéance
- Sortie consciente du TTY (tableau en couleur en mode interactif, texte brut en cas de redirection/pipe) et une option `--json` pour les scripts
- Prise en charge de stdin pour ajouter des tâches en masse
- Une interface graphique de bureau (`todo gui`) suivant Material Design 2, construite avec Swing, avec des thèmes clair, sombre et système, et une structure modulaire `src/gui/` — voir [docs/gui.md](../gui.md)
- Démarrage rapide et sans dépendances (bibliothèque standard de Java uniquement)

## Prérequis

- JDK 16 ou plus récent.

## Démarrage rapide

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Sans `make` :

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Une fois installé (ou via `java -cp build Main ...`) :

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Installer une version publiée

Comme alternative à la compilation depuis les sources, un pack de version peut être téléchargé depuis la [page Releases](../../releases). Seul un environnement d'exécution Java 16+ dans le `PATH` est nécessaire (aucune JVM n'est fournie) :

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Pour une installation ne nécessitant aucune configuration Java, chaque version fournit également un installateur natif avec son propre environnement d'exécution intégré — `.exe` (Windows), `.pkg` (macOS) ou `.deb` (Linux) — chacun étant une installation guidée avec une étape d'acceptation de licence.

Voir [docs/releasing.md](../releasing.md) pour le guide complet des deux options (y compris des notes spécifiques à chaque système d'exploitation pour les installateurs natifs) et la façon dont les mainteneurs publient une version.

## Documentation

Consultez [`docs/readme.md`](../readme.md) pour la référence complète des commandes, des options, des modes de sortie (y compris `--json`), le format du fichier sur disque, les codes de sortie et la structure du projet.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | **Français** | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Créé par Rajkumar A

</div>
