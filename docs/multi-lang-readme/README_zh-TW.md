<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI 待辦事項清單</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## 簡介

一款功能齊全、無相依性的 Java 待辦事項管理工具，可在終端機或桌面圖形介面中使用。支援新增、列出、設定優先順序、排程、編輯、完成與刪除任務，任務會在每次執行之間自動（且原子性地）儲存——命令列與圖形介面共用同一個任務檔案。

<details>
<summary><b>螢幕截圖</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="首頁（淺色）"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="首頁（深色）"></td>
  </tr>
  <tr>
    <td align="center"><sub>首頁（淺色）</sub></td>
    <td align="center"><sub>首頁（深色）</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="新增任務"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="編輯任務"></td>
  </tr>
  <tr>
    <td align="center"><sub>新增任務</sub></td>
    <td align="center"><sub>編輯任務</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="任務完成" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>任務完成</sub></td>
  </tr>
</table>

</details>

## 功能特色

- 持久化、原子寫入的儲存（`~/.todo-cli/tasks.csv`）
- 優先順序、截止日期、篩選與排序
- 完整編輯功能：重新命名、調整優先順序、重新排程、清除截止日期
- TTY 感知輸出（互動時顯示彩色表格，透過管線/重新導向時輸出純文字），並提供 `--json` 旗標供腳本使用
- 支援透過標準輸入批次新增任務
- 遵循 Material Design 2 的桌面圖形介面（`todo gui`），以 Swing 建構，支援淺色、深色與跟隨系統主題，採模組化的 `src/gui/` 架構——詳見 [docs/gui.md](../gui.md)
- 啟動快速，無第三方相依性（僅使用 Java 標準函式庫）

## 系統需求

- JDK 16 或更新版本。

## 快速開始

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

不使用 `make`：

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

安裝完成後（或透過 `java -cp build Main ...`）：

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## 安裝發行版

除了從原始碼編譯外，也可以從 [Releases 頁面](../../releases) 下載發行套件，只需要在 `PATH` 中有 Java 16 以上的執行環境即可（未隨附 JVM）：

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

若想完全不需設定 Java 的安裝方式，每個發行版也都附帶了內建自身執行環境的原生安裝程式 — `.exe`（Windows）、`.pkg`（macOS）或 `.deb`（Linux） — 每一種都是含授權同意步驟的引導式安裝。

兩種方式的完整說明（包含各作業系統對原生安裝程式的注意事項），以及維護者如何發布新版本，請參閱 [docs/releasing.md](../releasing.md)。

## 文件

完整的命令參考、旗標、輸出模式（包含 `--json`）、磁碟檔案格式、結束代碼與專案結構，請參見 [`docs/readme.md`](../readme.md)。

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | **繁體中文** | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

作者：Rajkumar A

</div>
