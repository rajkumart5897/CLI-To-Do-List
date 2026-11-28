<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Lista de Tarefas CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## O que é

Um gerenciador de tarefas em Java completo e sem dependências, utilizável pelo terminal ou por uma GUI de desktop. Adicione, liste, priorize, agende, edite, conclua e remova tarefas, com suas tarefas salvas automaticamente (e atomicamente) entre as execuções — a CLI e a GUI compartilham o mesmo arquivo de tarefas.

<details>
<summary><b>Capturas de tela</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Tela inicial (Claro)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Tela inicial (Escuro)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Tela inicial (Claro)</sub></td>
    <td align="center"><sub>Tela inicial (Escuro)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Adicionar tarefa"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Editar tarefa"></td>
  </tr>
  <tr>
    <td align="center"><sub>Adicionar tarefa</sub></td>
    <td align="center"><sub>Editar tarefa</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Tarefa concluída" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Tarefa concluída</sub></td>
  </tr>
</table>

</details>

## Funcionalidades

- Armazenamento persistente, com escrita atômica (`~/.todo-cli/tasks.csv`)
- Prioridades, datas de vencimento, filtragem e ordenação
- Edição completa: renomear, reprioritizar, reagendar, limpar uma data de vencimento
- Saída consciente de TTY (tabela colorida de forma interativa, texto simples quando redirecionado/encadeado) além de uma flag `--json` para scripts
- Suporte a stdin para adicionar tarefas em lote
- Uma GUI de desktop (`todo gui`) seguindo o Material Design 2, construída em Swing, com temas claro, escuro e que segue o sistema, e uma estrutura modular em `src/gui/` — veja [docs/gui.md](../gui.md)
- Inicialização rápida e sem dependências (apenas a biblioteca padrão do Java)

## Requisitos

- JDK 16 ou mais recente.

## Início rápido

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Sem `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Após instalado (ou via `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Instalando uma release

Como alternativa a compilar a partir do código-fonte, um pacote de release pode ser baixado da [página de Releases](../../releases). É necessário apenas um runtime Java 16+ no `PATH` (nenhuma JVM é incluída):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Para uma instalação que não exige nenhuma configuração de Java, toda release também inclui um instalador nativo com seu próprio runtime embutido — `.exe` (Windows), `.pkg` (macOS) ou `.deb` (Linux) — cada um com uma instalação guiada e uma etapa de aceite de licença.

Veja [docs/releasing.md](../releasing.md) para o passo a passo completo das duas opções (incluindo notas específicas de cada sistema operacional sobre os instaladores nativos) e como os mantenedores publicam uma release.

## Documentação

Veja [`docs/readme.md`](../readme.md) para a referência completa de comandos, flags, modos de saída (incluindo `--json`), o formato do arquivo em disco, códigos de saída e a estrutura do projeto.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | [Español](README_es.md) | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | **Português (Brasil)** | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Feito por Rajkumar A

</div>
