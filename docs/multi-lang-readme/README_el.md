<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Λίστα Εργασιών CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Τι είναι

Ένας πλήρης, χωρίς εξαρτήσεις διαχειριστής εργασιών σε Java, που μπορεί να χρησιμοποιηθεί είτε από το τερματικό είτε μέσω ενός γραφικού περιβάλλοντος επιφάνειας εργασίας. Προσθέστε, εμφανίστε, ιεραρχήστε, προγραμματίστε, επεξεργαστείτε, ολοκληρώστε και αφαιρέστε εργασίες, με τις εργασίες σας να αποθηκεύονται αυτόματα (και ατομικά) μεταξύ εκτελέσεων — το CLI και το GUI μοιράζονται το ίδιο αρχείο εργασιών.

<details>
<summary><b>Στιγμιότυπα οθόνης</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Αρχική οθόνη (Φωτεινό)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Αρχική οθόνη (Σκοτεινό)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Αρχική οθόνη (Φωτεινό)</sub></td>
    <td align="center"><sub>Αρχική οθόνη (Σκοτεινό)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Προσθήκη εργασίας"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Επεξεργασία εργασίας"></td>
  </tr>
  <tr>
    <td align="center"><sub>Προσθήκη εργασίας</sub></td>
    <td align="center"><sub>Επεξεργασία εργασίας</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Η εργασία ολοκληρώθηκε" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Η εργασία ολοκληρώθηκε</sub></td>
  </tr>
</table>

</details>

## Χαρακτηριστικά

- Μόνιμη αποθήκευση με ατομική εγγραφή (`~/.todo-cli/tasks.csv`)
- Προτεραιότητες, ημερομηνίες λήξης, φιλτράρισμα και ταξινόμηση
- Πλήρης επεξεργασία: μετονομασία, αλλαγή προτεραιότητας, επαναπρογραμματισμός, διαγραφή ημερομηνίας λήξης
- Έξοδος με επίγνωση TTY (έγχρωμος πίνακας σε διαδραστική χρήση, απλό κείμενο σε ανακατεύθυνση/σωλήνωση) συν μια επιλογή `--json` για scripting
- Υποστήριξη stdin για μαζική προσθήκη εργασιών
- Ένα GUI επιφάνειας εργασίας (`todo gui`) σύμφωνα με το Material Design 2, χτισμένο σε Swing, με ανοιχτόχρωμο, σκούρο θέμα και θέμα που ακολουθεί το σύστημα, και αρθρωτή δομή `src/gui/` — δείτε [docs/gui.md](../gui.md)
- Γρήγορη εκκίνηση χωρίς εξαρτήσεις (μόνο η τυπική βιβλιοθήκη Java)

## Απαιτήσεις

- JDK 16 ή νεότερο.

## Γρήγορη εκκίνηση

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Χωρίς `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Μετά την εγκατάσταση (ή μέσω `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Εγκατάσταση από έτοιμη έκδοση

Ως εναλλακτική λύση αντί της μεταγλώττισης από τον πηγαίο κώδικα, μπορείτε να κατεβάσετε ένα πακέτο έκδοσης από τη [σελίδα Releases](../../releases). Απαιτείται μόνο περιβάλλον εκτέλεσης Java 16+ στο `PATH` (δεν περιλαμβάνεται JVM):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Για εγκατάσταση χωρίς καμία ρύθμιση Java, κάθε έκδοση συνοδεύεται επίσης από έναν εγγενή εγκαταστάτη με το δικό του ενσωματωμένο περιβάλλον εκτέλεσης — `.exe` (Windows), `.pkg` (macOS) ή `.deb` (Linux) — καθένας με καθοδηγούμενη εγκατάσταση και βήμα αποδοχής άδειας χρήσης.

Δείτε το [docs/releasing.md](../releasing.md) για την πλήρη περιγραφή και των δύο επιλογών (συμπεριλαμβανομένων σημειώσεων ανά λειτουργικό σύστημα για τους εγγενείς εγκαταστάτες) καθώς και του τρόπου με τον οποίο οι συντηρητές εκδίδουν μια νέα έκδοση.

## Τεκμηρίωση

Δείτε το [`docs/readme.md`](../readme.md) για την πλήρη αναφορά εντολών, τις επιλογές, τις λειτουργίες εξόδου (συμπεριλαμβανομένου του `--json`), τη μορφή αρχείου στον δίσκο, τους κωδικούς εξόδου και τη δομή του έργου.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | **Ελληνικά** | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Δημιουργήθηκε από τον Rajkumar A

</div>
