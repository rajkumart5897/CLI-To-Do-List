<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI ടു-ഡു ലിസ്റ്റ്</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## ഇതെന്താണ്

ടെർമിനലിൽ നിന്നോ ഡെസ്ക്ടോപ്പ് ജിയുഐയിലൂടെയോ ഉപയോഗിക്കാവുന്ന, ആശ്രിതത്വങ്ങളില്ലാത്ത പൂർണ്ണ സവിശേഷതകളുള്ള ഒരു Java ടാസ്ക് മാനേജർ. ടാസ്കുകൾ ചേർക്കുക, പട്ടികപ്പെടുത്തുക, മുൻഗണന നൽകുക, ഷെഡ്യൂൾ ചെയ്യുക, എഡിറ്റ് ചെയ്യുക, പൂർത്തിയാക്കുക, നീക്കം ചെയ്യുക — നിങ്ങളുടെ ടാസ്കുകൾ ഓരോ റൺ കഴിയുമ്പോഴും ഓട്ടോമാറ്റിക്കായി (ആറ്റോമിക്കായി) സേവ് ചെയ്യപ്പെടും. CLI-യും GUI-യും ഒരേ ടാസ്ക് ഫയൽ തന്നെ പങ്കിടുന്നു.

<details>
<summary><b>സ്ക്രീൻഷോട്ടുകൾ</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="ഹോം പേജ് (ലൈറ്റ്)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="ഹോം പേജ് (ഡാർക്ക്)"></td>
  </tr>
  <tr>
    <td align="center"><sub>ഹോം പേജ് (ലൈറ്റ്)</sub></td>
    <td align="center"><sub>ഹോം പേജ് (ഡാർക്ക്)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="ടാസ്ക് ചേർക്കുക"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="ടാസ്ക് എഡിറ്റ് ചെയ്യുക"></td>
  </tr>
  <tr>
    <td align="center"><sub>ടാസ്ക് ചേർക്കുക</sub></td>
    <td align="center"><sub>ടാസ്ക് എഡിറ്റ് ചെയ്യുക</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="ടാസ്ക് പൂർത്തിയായി" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>ടാസ്ക് പൂർത്തിയായി</sub></td>
  </tr>
</table>

</details>

## സവിശേഷതകൾ

- സ്ഥിരമായതും ആറ്റോമിക്കായി എഴുതപ്പെടുന്നതുമായ സ്റ്റോറേജ് (`~/.todo-cli/tasks.csv`)
- മുൻഗണനകൾ, അവസാന തീയതികൾ, ഫിൽട്ടറിംഗ്, സോർട്ടിംഗ്
- പൂർണ്ണമായ എഡിറ്റിംഗ്: പേര് മാറ്റുക, മുൻഗണന മാറ്റുക, ഷെഡ്യൂൾ മാറ്റുക, അവസാന തീയതി മായ്ക്കുക
- TTY തിരിച്ചറിയുന്ന ഔട്ട്‌പുട്ട് (ഇന്ററാക്ടീവ് ആയിരിക്കുമ്പോൾ നിറമുള്ള പട്ടിക, പൈപ്പ്/റീഡയറക്ട് ചെയ്യുമ്പോൾ പ്ലെയിൻ ടെക്സ്റ്റ്), സ്ക്രിപ്റ്റിംഗിനായി ഒരു `--json` ഫ്ലാഗ്
- കൂട്ടമായി ടാസ്കുകൾ ചേർക്കാൻ stdin പിന്തുണ
- Material Design 2 പിന്തുടരുന്ന ഒരു ഡെസ്ക്ടോപ്പ് GUI (`todo gui`), Swing ഉപയോഗിച്ച് നിർമ്മിച്ചത്, ലൈറ്റ്, ഡാർക്ക്, സിസ്റ്റം പിന്തുടരുന്ന തീമുകളോടെയും മോഡുലാർ `src/gui/` ഘടനയോടെയും — [docs/gui.md](../gui.md) കാണുക
- വേഗത്തിലുള്ളതും ആശ്രിതത്വങ്ങളില്ലാത്തതുമായ സ്റ്റാർട്ടപ്പ് (Java സ്റ്റാൻഡേർഡ് ലൈബ്രറി മാത്രം)

## ആവശ്യകതകൾ

- JDK 16 അല്ലെങ്കിൽ പുതിയത്.

## ദ്രുത തുടക്കം

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

`make` ഇല്ലാതെ:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

ഇൻസ്റ്റാൾ ചെയ്തതിന് ശേഷം (അല്ലെങ്കിൽ `java -cp build Main ...` വഴി):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## ഒരു റിലീസ് ഇൻസ്റ്റാൾ ചെയ്യുക

സോഴ്‌സിൽ നിന്ന് ബിൽഡ് ചെയ്യുന്നതിന് പകരമായി, [Releases പേജിൽ](../../releases) നിന്ന് ഒരു റിലീസ് ബണ്ടിൽ ഡൗൺലോഡ് ചെയ്യാം. ഇതിന് `PATH`-ൽ Java 16+ റൺടൈം മാത്രമേ ആവശ്യമുള്ളൂ (ഒരു JVM-ഉം ഉൾപ്പെടുത്തിയിട്ടില്ല):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Java ക്രമീകരണം ഒട്ടും ആവശ്യമില്ലാത്ത ഒരു ഇൻസ്റ്റാളേഷനായി, ഓരോ റിലീസിലും അതിന്റേതായ റൺടൈം ഉൾച്ചേർത്ത ഒരു നേറ്റീവ് ഇൻസ്റ്റാളറും ഉൾപ്പെടുന്നു — `.exe` (Windows), `.pkg` (macOS), അല്ലെങ്കിൽ `.deb` (Linux) — ഓരോന്നും ലൈസൻസ് അംഗീകാര ഘട്ടത്തോടെയുള്ള ഗൈഡഡ് ഇൻസ്റ്റാളേഷനാണ്.

രണ്ട് ഓപ്ഷനുകളുടെയും പൂർണ്ണമായ വിവരണത്തിനും (നേറ്റീവ് ഇൻസ്റ്റാളറുകൾക്കായുള്ള ഓരോ OS-നുമുള്ള കുറിപ്പുകൾ ഉൾപ്പെടെ) മെയിന്റെയിനർമാർ എങ്ങനെ ഒരു റിലീസ് പുറത്തിറക്കുന്നു എന്നതിനും [docs/releasing.md](../releasing.md) കാണുക.

## ഡോക്യുമെന്റേഷൻ

പൂർണ്ണമായ കമാൻഡ് റഫറൻസ്, ഫ്ലാഗുകൾ, ഔട്ട്‌പുട്ട് മോഡുകൾ (`--json` ഉൾപ്പെടെ), ഡിസ്കിലെ ഫയൽ ഫോർമാറ്റ്, എക്സിറ്റ് കോഡുകൾ, പ്രോജക്റ്റ് ഘടന എന്നിവയ്ക്കായി [`docs/readme.md`](../readme.md) കാണുക.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | **മലയാളം** | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Rajkumar A നിർമ്മിച്ചത്

</div>
