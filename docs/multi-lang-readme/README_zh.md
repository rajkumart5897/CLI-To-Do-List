<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI 待办事项列表</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## 简介

一款功能齐全、无依赖的 Java 待办事项管理器，既可在终端中使用，也可通过桌面图形界面使用。支持添加、列出、设置优先级、安排日程、编辑、完成和删除任务，任务会在每次运行之间自动（且原子性地）保存——命令行与图形界面共用同一个任务文件。

<details>
<summary><b>截图</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="主页（浅色）"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="主页（深色）"></td>
  </tr>
  <tr>
    <td align="center"><sub>主页（浅色）</sub></td>
    <td align="center"><sub>主页（深色）</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="添加任务"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="编辑任务"></td>
  </tr>
  <tr>
    <td align="center"><sub>添加任务</sub></td>
    <td align="center"><sub>编辑任务</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="任务完成" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>任务完成</sub></td>
  </tr>
</table>

</details>

## 功能特性

- 持久化、原子写入的存储（`~/.todo-cli/tasks.csv`）
- 优先级、截止日期、筛选与排序
- 完整的编辑功能：重命名、更改优先级、重新安排日程、清除截止日期
- 支持 TTY 感知输出（交互时显示彩色表格，管道/重定向时输出纯文本），并提供 `--json` 标志用于脚本化
- 支持通过标准输入批量添加任务
- 遵循 Material Design 2 规范的桌面图形界面（`todo gui`），基于 Swing 构建，支持浅色、深色和跟随系统主题，采用模块化的 `src/gui/` 结构——详见 [docs/gui.md](../gui.md)
- 启动迅速，无第三方依赖（仅使用 Java 标准库）

## 环境要求

- JDK 16 或更高版本。

## 快速开始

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

安装完成后（或通过 `java -cp build Main ...`）：

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## 安装发行版

除了从源码编译外，也可以从 [Releases 页面](../../releases) 下载发行包，只需要在 `PATH` 中有 Java 16+ 运行环境即可（不附带 JVM）：

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

如果希望完全不需要配置 Java 的安装方式，每个发行版还附带了内置自身运行环境的原生安装程序 — `.exe`（Windows）、`.pkg`（macOS）或 `.deb`（Linux） — 每种都是带有许可协议确认步骤的引导式安装。

两种方式的完整说明（包括各操作系统针对原生安装程序的注意事项），以及维护者如何发布新版本，请参阅 [docs/releasing.md](../releasing.md)。

## 文档

完整的命令参考、标志、输出模式（包括 `--json`）、磁盘文件格式、退出代码和项目结构，请参见 [`docs/readme.md`](../readme.md)。

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | **简体中文** | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

作者：Rajkumar A

</div>
