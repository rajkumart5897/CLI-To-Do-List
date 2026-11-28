<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI To-Do リスト</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## 概要

依存関係のないフル機能の Java 製タスク管理ツールで、ターミナルからでもデスクトップ GUI からでも利用できます。タスクの追加・一覧表示・優先度設定・期限設定・編集・完了・削除ができ、実行間でタスクが自動的に（かつアトミックに）保存されます。CLI と GUI は同じタスクファイルを共有します。

<details>
<summary><b>スクリーンショット</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="ホーム画面（ライト）"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="ホーム画面（ダーク）"></td>
  </tr>
  <tr>
    <td align="center"><sub>ホーム画面（ライト）</sub></td>
    <td align="center"><sub>ホーム画面（ダーク）</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="タスクの追加"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="タスクの編集"></td>
  </tr>
  <tr>
    <td align="center"><sub>タスクの追加</sub></td>
    <td align="center"><sub>タスクの編集</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="タスク完了" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>タスク完了</sub></td>
  </tr>
</table>

</details>

## 特長

- 永続的でアトミックに書き込まれるストレージ（`~/.todo-cli/tasks.csv`）
- 優先度、期限、フィルタリング、並べ替え
- 名前変更、優先度変更、期限変更、期限クリアなど完全な編集機能
- TTY を検知する出力（対話時はカラーのテーブル、パイプ/リダイレクト時はプレーンテキスト）、スクリプト用の `--json` フラグ
- 標準入力からの一括タスク追加に対応
- Material Design 2 に準拠したデスクトップ GUI（`todo gui`）。Swing 製で、ライト・ダーク・システム追従のテーマとモジュール化された `src/gui/` 構成を採用 — 詳細は [docs/gui.md](../gui.md) を参照
- 高速で依存関係のない起動（Java 標準ライブラリのみ使用）

## 必要環境

- JDK 16 以降。

## クイックスタート

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

`make` を使わない場合：

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

インストール後（または `java -cp build Main ...` 経由）：

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## リリース版のインストール

ソースからビルドする代わりに、[Releasesページ](../../releases) からリリースバンドルをダウンロードすることもできます。必要なのは `PATH` 上のJava 16以降のランタイムだけです（JVMは同梱されていません）：

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Javaの設定を一切必要としないインストールを望む場合、各リリースには独自のランタイムを同梱したネイティブインストーラーも用意されています — `.exe`（Windows）、`.pkg`（macOS）、`.deb`（Linux） — いずれもライセンス同意の手順を含むガイド付きインストールです。

両方の方法の詳しい手順（ネイティブインストーラーに関するOSごとの注意点を含む）や、メンテナーがリリースを作成する方法については [docs/releasing.md](../releasing.md) を参照してください。

## ドキュメント

コマンドの全リファレンス、フラグ、出力モード（`--json` を含む）、ディスク上のファイル形式、終了コード、プロジェクト構成については [`docs/readme.md`](../readme.md) を参照してください。

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | **日本語** | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

作者：Rajkumar A

</div>
