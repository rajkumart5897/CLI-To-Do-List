<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI செய்ய வேண்டிய பட்டியல்</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## இது என்ன

முனையத்திலிருந்தோ அல்லது டெஸ்க்டாப் GUI வழியாகவோ பயன்படுத்தக்கூடிய, சார்புகள் இல்லாத முழுமையான அம்சங்களைக் கொண்ட ஜாவா பணி மேலாளர். பணிகளைச் சேர்க்கவும், பட்டியலிடவும், முன்னுரிமை கொடுக்கவும், திட்டமிடவும், திருத்தவும், முடிக்கவும், நீக்கவும் முடியும் — ஒவ்வொரு இயக்கத்திற்கும் இடையில் உங்கள் பணிகள் தானாகவே (ஒரே நேரத்தில்) சேமிக்கப்படும். CLI மற்றும் GUI ஒரே பணிக் கோப்பைப் பகிர்ந்து கொள்கின்றன.

<details>
<summary><b>திரைப்படங்கள்</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="முகப்புப் பக்கம் (வெளிர்)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="முகப்புப் பக்கம் (இருள்)"></td>
  </tr>
  <tr>
    <td align="center"><sub>முகப்புப் பக்கம் (வெளிர்)</sub></td>
    <td align="center"><sub>முகப்புப் பக்கம் (இருள்)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="பணி சேர்க்க"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="பணியைத் திருத்த"></td>
  </tr>
  <tr>
    <td align="center"><sub>பணி சேர்க்க</sub></td>
    <td align="center"><sub>பணியைத் திருத்த</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="பணி முடிந்தது" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>பணி முடிந்தது</sub></td>
  </tr>
</table>

</details>

## அம்சங்கள்

- நிலையான, அணு முறையில் எழுதப்படும் சேமிப்பு (`~/.todo-cli/tasks.csv`)
- முன்னுரிமைகள், கெடு தேதிகள், வடிகட்டுதல் மற்றும் வரிசைப்படுத்துதல்
- முழுமையான திருத்தம்: பெயர் மாற்றம், முன்னுரிமை மாற்றம், மறு திட்டமிடல், கெடு தேதியை அழித்தல்
- TTY-உணர்வுள்ள வெளியீடு (ஊடாடும் பயன்பாட்டில் வண்ணமயமான அட்டவணை, பைப்/திருப்பிவிடும்போது எளிய உரை) மற்றும் ஸ்கிரிப்டிங்கிற்கான `--json` கொடி
- பல பணிகளை ஒரே நேரத்தில் சேர்க்க stdin ஆதரவு
- Material Design 2 ஐப் பின்பற்றும் டெஸ்க்டாப் GUI (`todo gui`), Swing இல் கட்டமைக்கப்பட்டது, வெளிர், இருள் மற்றும் கணினியைப் பின்பற்றும் தீம்களுடனும், modular `src/gui/` அமைப்புடனும் — [docs/gui.md](../gui.md) பார்க்கவும்
- வேகமான, சார்பு இல்லாத தொடக்கம் (ஜாவா தர நூலகம் மட்டுமே)

## தேவைகள்

- JDK 16 அல்லது புதியது.

## விரைவு தொடக்கம்

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

`make` இல்லாமல்:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

நிறுவிய பின் (அல்லது `java -cp build Main ...` வழியாக):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## ஒரு வெளியீட்டை நிறுவுதல்

மூலத்திலிருந்து உருவாக்குவதற்குப் பதிலாக, [Releases பக்கத்தில்](../../releases) இருந்து ஒரு வெளியீட்டுத் தொகுப்பைப் பதிவிறக்கம் செய்யலாம். இதற்கு `PATH`-ல் Java 16+ இயக்க சூழல் மட்டுமே தேவை (எந்த JVM-உம் சேர்க்கப்படவில்லை):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Java அமைப்பு எதுவும் தேவையில்லாத நிறுவலுக்கு, ஒவ்வொரு வெளியீட்டிலும் அதன் சொந்த உள்ளமைக்கப்பட்ட இயக்க சூழலுடன் கூடிய நேட்டிவ் நிறுவி இணைக்கப்பட்டுள்ளது — `.exe` (Windows), `.pkg` (macOS), அல்லது `.deb` (Linux) — ஒவ்வொன்றும் உரிம ஒப்புதல் படியுடன் வழிகாட்டப்பட்ட நிறுவலாகும்.

இரண்டு விருப்பங்களின் முழு வழிகாட்டிக்கும் (நேட்டிவ் நிறுவிகளுக்கான OS வாரியான குறிப்புகள் உட்பட), பராமரிப்பாளர்கள் ஒரு வெளியீட்டை எவ்வாறு வெளியிடுகிறார்கள் என்பதற்கும் [docs/releasing.md](../releasing.md) ஐப் பார்க்கவும்.

## ஆவணப்படுத்தல்

முழுமையான கட்டளை குறிப்பு, கொடிகள், வெளியீட்டு முறைகள் (`--json` உட்பட), வட்டில் உள்ள கோப்பு வடிவம், வெளியேறும் குறியீடுகள் மற்றும் திட்ட அமைப்பு ஆகியவற்றிற்கு [`docs/readme.md`](../readme.md) ஐப் பார்க்கவும்.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | **தமிழ்**

<a href="#top">⬆️ Back to top</a>

Rajkumar A ஆல் உருவாக்கப்பட்டது

</div>
