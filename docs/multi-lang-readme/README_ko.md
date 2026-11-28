<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI 할 일 목록</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## 소개

의존성이 없는 완전한 기능의 Java 할 일 관리 도구로, 터미널 또는 데스크톱 GUI에서 사용할 수 있습니다. 작업을 추가, 목록 표시, 우선순위 지정, 일정 설정, 편집, 완료, 삭제할 수 있으며, 실행 간에 작업이 자동으로(원자적으로) 저장됩니다. CLI와 GUI는 동일한 작업 파일을 공유합니다.

<details>
<summary><b>스크린샷</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="홈 화면 (라이트)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="홈 화면 (다크)"></td>
  </tr>
  <tr>
    <td align="center"><sub>홈 화면 (라이트)</sub></td>
    <td align="center"><sub>홈 화면 (다크)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="작업 추가"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="작업 편집"></td>
  </tr>
  <tr>
    <td align="center"><sub>작업 추가</sub></td>
    <td align="center"><sub>작업 편집</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="작업 완료" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>작업 완료</sub></td>
  </tr>
</table>

</details>

## 기능

- 영구적이고 원자적으로 기록되는 저장소 (`~/.todo-cli/tasks.csv`)
- 우선순위, 마감일, 필터링 및 정렬
- 이름 변경, 우선순위 변경, 일정 재조정, 마감일 삭제 등 완전한 편집 기능
- TTY를 인식하는 출력(대화형에서는 컬러 테이블, 파이프/리디렉션 시 일반 텍스트)과 스크립트용 `--json` 플래그
- 표준 입력을 통한 일괄 작업 추가 지원
- Material Design 2를 따르는 데스크톱 GUI(`todo gui`). Swing 기반이며 라이트, 다크, 시스템 설정 따르기 테마와 모듈식 `src/gui/` 구조를 제공 — 자세한 내용은 [docs/gui.md](../gui.md) 참고
- 빠르고 의존성 없는 시작 (Java 표준 라이브러리만 사용)

## 요구 사항

- JDK 16 이상.

## 빠른 시작

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

`make` 없이:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

설치 후(또는 `java -cp build Main ...`를 통해):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## 릴리스 설치하기

소스에서 빌드하는 대신, [Releases 페이지](../../releases)에서 릴리스 번들을 다운로드할 수도 있습니다. `PATH`에 Java 16+ 런타임만 있으면 됩니다(JVM은 포함되어 있지 않습니다):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Java 설정이 전혀 필요 없는 설치를 원한다면, 각 릴리스에는 자체 런타임이 내장된 네이티브 설치 프로그램도 함께 제공됩니다 — `.exe`(Windows), `.pkg`(macOS), `.deb`(Linux) — 각각 라이선스 동의 단계를 포함한 안내형 설치입니다.

두 설치 방법에 대한 전체 안내(네이티브 설치 프로그램에 대한 OS별 참고 사항 포함)와 관리자가 릴리스를 만드는 방법은 [docs/releasing.md](../releasing.md)를 참고하세요.

## 문서

전체 명령어 참조, 플래그, 출력 모드(`--json` 포함), 디스크 파일 형식, 종료 코드 및 프로젝트 구조는 [`docs/readme.md`](../readme.md)를 참고하세요.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | **한국어** | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

제작자: Rajkumar A

</div>
