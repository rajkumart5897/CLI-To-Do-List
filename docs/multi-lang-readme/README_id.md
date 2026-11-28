<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Daftar Tugas CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Tentang Aplikasi Ini

Pengelola daftar tugas berbasis Java yang lengkap fitur dan bebas dependensi, dapat digunakan baik dari terminal maupun melalui GUI desktop. Tambah, tampilkan, tentukan prioritas, jadwalkan, edit, selesaikan, dan hapus tugas, dengan tugas Anda tersimpan otomatis (dan atomik) di antara setiap eksekusi — CLI dan GUI berbagi file tugas yang sama.

<details>
<summary><b>Tangkapan Layar</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Halaman Utama (Terang)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Halaman Utama (Gelap)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Halaman Utama (Terang)</sub></td>
    <td align="center"><sub>Halaman Utama (Gelap)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Tambah Tugas"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Edit Tugas"></td>
  </tr>
  <tr>
    <td align="center"><sub>Tambah Tugas</sub></td>
    <td align="center"><sub>Edit Tugas</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Tugas Selesai" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Tugas Selesai</sub></td>
  </tr>
</table>

</details>

## Fitur

- Penyimpanan persisten yang ditulis secara atomik (`~/.todo-cli/tasks.csv`)
- Prioritas, tanggal jatuh tempo, pemfilteran, dan pengurutan
- Pengeditan lengkap: ganti nama, ubah prioritas, jadwalkan ulang, hapus tanggal jatuh tempo
- Output yang sadar TTY (tabel berwarna saat interaktif, teks biasa saat di-pipe/dialihkan) ditambah flag `--json` untuk scripting
- Dukungan stdin untuk menambahkan tugas secara massal
- GUI desktop (`todo gui`) mengikuti Material Design 2, dibangun dengan Swing, dengan tema terang, gelap, dan mengikuti sistem, serta struktur modular `src/gui/` — lihat [docs/gui.md](../gui.md)
- Startup cepat dan bebas dependensi (hanya pustaka standar Java)

## Persyaratan

- JDK 16 atau lebih baru.

## Mulai Cepat

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Tanpa `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Setelah terpasang (atau melalui `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Memasang Rilis

Sebagai alternatif membangun dari kode sumber, paket rilis dapat diunduh dari [halaman Releases](../../releases). Hanya memerlukan runtime Java 16+ di `PATH` (tidak menyertakan JVM apa pun):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Untuk pemasangan yang sama sekali tidak memerlukan pengaturan Java, setiap rilis juga menyertakan installer native dengan runtime bawaannya sendiri — `.exe` (Windows), `.pkg` (macOS), atau `.deb` (Linux) — masing-masing berupa instalasi terpandu dengan langkah persetujuan lisensi.

Lihat [docs/releasing.md](../releasing.md) untuk panduan lengkap kedua opsi tersebut (termasuk catatan khusus per OS untuk installer native) dan cara maintainer merilis versi baru.

## Dokumentasi

Lihat [`docs/readme.md`](../readme.md) untuk referensi perintah lengkap, flag, mode output (termasuk `--json`), format file di disk, kode keluar, dan struktur proyek.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | **Bahasa Indonesia** | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Dibuat oleh Rajkumar A

</div>
