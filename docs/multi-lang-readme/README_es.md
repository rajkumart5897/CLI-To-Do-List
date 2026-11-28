<p align="center">
  <img src="../../assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>Lista de Tareas CLI</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## Qué es

Un gestor de tareas en Java completo y sin dependencias, utilizable desde la terminal o mediante una GUI de escritorio. Agrega, lista, prioriza, programa, edita, completa y elimina tareas; tus tareas se guardan automáticamente (y de forma atómica) entre ejecuciones, y la CLI y la GUI comparten el mismo archivo de tareas.

<details>
<summary><b>Capturas de pantalla</b></summary>

<table>
  <tr>
    <td width="50%"><img src="../../assets/home-light.png" alt="Pantalla principal (Claro)"></td>
    <td width="50%"><img src="../../assets/home-dark.png" alt="Pantalla principal (Oscuro)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Pantalla principal (Claro)</sub></td>
    <td align="center"><sub>Pantalla principal (Oscuro)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="../../assets/add-task.png" alt="Agregar tarea"></td>
    <td width="50%"><img src="../../assets/edit-task.png" alt="Editar tarea"></td>
  </tr>
  <tr>
    <td align="center"><sub>Agregar tarea</sub></td>
    <td align="center"><sub>Editar tarea</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="../../assets/task-done.png" alt="Tarea completada" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Tarea completada</sub></td>
  </tr>
</table>

</details>

## Características

- Almacenamiento persistente con escritura atómica (`~/.todo-cli/tasks.csv`)
- Prioridades, fechas de vencimiento, filtrado y ordenamiento
- Edición completa: renombrar, cambiar prioridad, reprogramar, borrar fecha de vencimiento
- Salida consciente de TTY (tabla en color en modo interactivo, texto plano al redirigir/canalizar) más una opción `--json` para scripting
- Soporte de stdin para agregar tareas en lote
- Una GUI de escritorio (`todo gui`) siguiendo Material Design 2, construida con Swing, con temas claro, oscuro y según el sistema, y una estructura modular en `src/gui/` — ver [docs/gui.md](../gui.md)
- Arranque rápido y sin dependencias (solo la biblioteca estándar de Java)

## Requisitos

- JDK 16 o superior.

## Inicio rápido

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Sin `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Una vez instalado (o mediante `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
todo gui                                        # or open the desktop GUI
```

## Instalar una versión publicada

Como alternativa a compilar desde el código fuente, se puede descargar un paquete de versión desde la [página de Releases](../../releases). Solo necesita un entorno de ejecución Java 16+ en el `PATH` (no incluye ninguna JVM):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

Para una instalación que no requiera ninguna configuración de Java, cada versión también incluye un instalador nativo con su propio entorno de ejecución integrado — `.exe` (Windows), `.pkg` (macOS) o `.deb` (Linux) —, cada uno con una instalación guiada y un paso de aceptación de licencia.

Consulta [docs/releasing.md](../releasing.md) para ver la guía completa de ambas opciones (incluidas notas específicas de cada sistema operativo sobre los instaladores nativos) y cómo los mantenedores publican una versión.

## Documentación

Consulta [`docs/readme.md`](../readme.md) para la referencia completa de comandos, opciones, modos de salida (incluido `--json`), el formato del archivo en disco, los códigos de salida y la estructura del proyecto.

<div align="center">

<a id="languages"></a>

🌐 [English](../../readme.md) | [简体中文](README_zh.md) | [繁體中文](README_zh-TW.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Türkçe](README_tr.md) | [Русский](README_ru.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [Deutsch](README_de.md) | **Español** | [Français](README_fr.md) | [Українська](README_uk.md) | [Polski](README_pl.md) | [Português (Brasil)](README_pt-BR.md) | [العربية](README_ar.md) | [فارسی](README_fa.md) | [Bahasa Indonesia](README_id.md) | [Italiano](README_it.md) | [Ελληνικά](README_el.md) | [മലയാളം](README_ml.md) | [Roman Urdu](README_ur-Latn.md) | [Română](README_ro.md) | [Български](README_bg.md) | [தமிழ்](README_ta.md)

<a href="#top">⬆️ Back to top</a>

Hecho por Rajkumar A

</div>
