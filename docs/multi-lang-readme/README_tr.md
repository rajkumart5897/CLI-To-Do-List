<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI Yapılacaklar Listesi</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Nedir

Terminalden veya masaüstü GUI üzerinden kullanılabilen, bağımlılığı olmayan, tam özellikli bir Java yapılacaklar listesi yöneticisi. Görev ekleyin, listeleyin, önceliklendirin, zamanlayın, düzenleyin, tamamlayın ve kaldırın; görevleriniz çalıştırmalar arasında otomatik olarak (ve atomik şekilde) kaydedilir — CLI ve GUI aynı görev dosyasını paylaşır.

<details>
<summary><b>Ekran Görüntüleri</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Ana sayfa (Açık)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Ana sayfa (Koyu)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Ana sayfa (Açık)</sub></td>
    <td align="center"><sub>Ana sayfa (Koyu)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Görev Ekle"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Görev Düzenle"></td>
  </tr>
  <tr>
    <td align="center"><sub>Görev Ekle</sub></td>
    <td align="center"><sub>Görev Düzenle</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Görev Tamamlandı" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Görev Tamamlandı</sub></td>
  </tr>
</table>

</details>

## Özellikler

- Kalıcı, atomik olarak yazılan depolama (`~/.todo-cli/tasks.csv`)
- Öncelikler, bitiş tarihleri, filtreleme ve sıralama
- Tam düzenleme: yeniden adlandırma, önceliği değiştirme, yeniden zamanlama, bitiş tarihini temizleme
- TTY farkında çıktı (etkileşimli kullanımda renkli tablo, yönlendirme/pipe durumunda düz metin) ve betikleme için `--json` bayrağı
- Toplu görev eklemek için stdin desteği
- Material Design 2'yi takip eden masaüstü GUI (`todo gui`); Swing üzerine inşa edilmiş, açık, koyu ve sistemi takip eden temalara ve modüler bir `src/gui/` yapısına sahip — bkz. [docs/gui.md](../gui.md)
- Hızlı, bağımlılıksız başlatma (yalnızca Java standart kütüphanesi)

## Gereksinimler

- JDK 16 veya daha yenisi.

## Hızlı Başlangıç

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

`make` olmadan:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Kurulduktan sonra (veya `java -cp build Main ...` ile):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Bir Sürümü Kurmak

Kaynak koddan derlemeye alternatif olarak, [Releases sayfasından](../../releases) bir sürüm paketi indirilebilir. Bunun için `PATH` üzerinde yalnızca bir Java 16+ çalışma zamanı gerekir (herhangi bir JVM dahil değildir):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Java ayarı gerektirmeyen bir kurulum için, her sürümde kendi dahili çalışma zamanına sahip bir yerel yükleyici de bulunur — `.exe` (Windows), `.pkg` (macOS) veya `.deb` (Linux) — her biri lisans onay adımı içeren rehberli bir kurulumdur.

Her iki seçeneğin de tam anlatımı (yerel yükleyiciler için işletim sistemine özgü notlar dahil) ve bakımcıların bir sürümü nasıl yayımladığı için [docs/releasing.md](../releasing.md) sayfasına bakın.

## Dokümantasyon

Tam komut referansı, bayraklar, çıktı modları (`--json` dahil), disk üzerindeki dosya biçimi, çıkış kodları ve proje yapısı için [`docs/readme.md`](../readme.md) dosyasına bakın.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | **Türkçe** | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Rajkumar A tarafından yapıldı

</div>
