# Installing & Releasing

## Installing from a release

Every release bundle (`todo-cli-<version>.tar.gz` / `.zip`) contains:

```
todo-cli-<version>/
  todo-cli.jar     the app, packaged as a single runnable JAR
  bin/todo         launcher script (java -jar ...)
  readme.md
  docs/
```

This only needs a **Java 16+ runtime on your PATH** — the bundle does not
ship a JVM. If you don't already have one, install a JDK (e.g. from
[Adoptium](https://adoptium.net/)) first.

```bash
tar -xzf todo-cli-<version>.tar.gz   # or: unzip todo-cli-<version>.zip
cd todo-cli-<version>
./bin/todo help                      # run directly...
# ...or put it on your PATH:
mkdir -p ~/.local/bin
cp -r . ~/.local/opt/todo-cli && ln -s ~/.local/opt/todo-cli/bin/todo ~/.local/bin/todo
```

You can also run the JAR directly without the launcher script:

```bash
java -jar todo-cli.jar add "Buy milk" -p high
```

Building from source with `make` (see the [top-level readme](../readme.md))
remains the other supported option and needs only a JDK as well.

## Installing with a native installer (.exe / .pkg / .deb)

Releases also attach a native installer per OS, each with its own private
JVM bundled in (via `jpackage`/`jlink`) — nothing to install first, just
run it:

- **Windows** (`todo-cli-<version>-windows.exe`) — double-click it. The
  wizard shows the license (Apache License 2.0) for you to accept, lets you
  pick the install folder, and offers a Start Menu entry and a desktop
  shortcut.
- **macOS** (`todo-cli-<version>-macos.pkg`) — double-click it to open it
  in Installer.app, which walks you through the license and the install
  itself, same as any other macOS `.pkg`. (Unsigned packages trigger
  Gatekeeper's "unidentified developer" warning on first open — right-click
  → **Open** once to get past it.) It installs `todo-cli.app` to
  `/Applications`, but — like any `.app` bundle — that's not automatically
  on your shell `PATH`, so run it from Terminal as
  `/Applications/todo-cli.app/Contents/MacOS/todo-cli help`, or
  `ln -s /Applications/todo-cli.app/Contents/MacOS/todo-cli
  /usr/local/bin/todo-cli` once to get a plain `todo-cli`.
- **Linux** (`todo-cli-<version>-linux.deb`) — `sudo apt install
  ./todo-cli-<version>-linux.deb` (or `sudo dpkg -i ...`). This one *does*
  land on `PATH` — a `postinst` script symlinks the installed binary
  (`/opt/todo-cli/bin/todo-cli`) into `/usr/bin`, so `todo-cli help` works
  right away from a fresh terminal. (jpackage's `.deb` output doesn't do
  this by itself; the symlink is added by the `postinst`/`postrm` override
  in [`packaging/linux`](../packaging/linux), which the release workflow
  points `jpackage --resource-dir` at.) Debian packaging convention also
  doesn't do interactive EULA prompts, so the license is installed as the
  package's copyright/license documentation
  (`/usr/share/doc/todo-cli/copyright` or similar) rather than a step you
  click through.

  The package also adds a desktop/application-menu shortcut named
  "CLI To-Do List", using the splash-screen image as its icon, that opens
  the GUI (`todo-cli gui`) directly — built as a second jpackage launcher
  (see `packaging/linux/todo-cli-gui.properties`) so double-clicking it
  doesn't just print CLI help into a window with no terminal attached to
  show it in. The plain `todo-cli` launcher also gets a desktop entry (a
  side effect of jpackage's `--add-launcher`, with no per-launcher way to
  opt out), but it's hidden from menus/app grids via `NoDisplay=true`
  (`packaging/linux/todo-cli.desktop`) since double-clicking it would have
  that exact same silent-no-terminal problem.

Windows, unlike Linux, does **not** end up on `PATH` either — jpackage has
no option for that, so a fresh terminal won't recognize `todo-cli` right
after installing. The Start Menu entry and desktop shortcut (from
`--win-menu`/`--win-shortcut`) launch it fine either way; for a terminal,
run it by its installed path directly (typically
`"C:\Program Files\todo-cli\todo-cli.exe"`) or add that folder to `PATH`
yourself. All three installers start the CLI by default (`todo-cli gui`
opens the desktop GUI instead). None of
this changes **where your data lives** — installing the app is separate
from where it stores your tasks. Every build (lightweight bundle or native
installer alike) still saves to `~/.todo-cli/tasks.csv` by default, or to
`$TODO_CLI_HOME/tasks.csv` if you set that environment variable first —
see [docs/file-format.md](file-format.md). Uninstalling the app (Windows
"Add or remove programs", macOS dragging `todo-cli.app` to the Trash —
`.pkg` has no built-in uninstaller, so also remove any symlink you made
by hand — or `sudo apt remove todo-cli` on Linux) does **not** delete
that data directory, so your tasks survive a reinstall; remove it
yourself if you want a clean slate.

## CI builds

[`.github/workflows/build.yml`](../.github/workflows/build.yml) runs on
every push and pull request to `main`. It compiles the sources, packages
`todo-cli.jar`, assembles the installable `.tar.gz`/`.zip` bundle described
above, and uploads all three as workflow run artifacts (Actions tab →
the run → **Artifacts**). It never publishes a GitHub Release.

## Cutting a release

[`.github/workflows/release.yml`](../.github/workflows/release.yml) is
**manual only** (`workflow_dispatch`) — nothing is ever released
automatically on push. It builds the lightweight bundle above *and* the
three native installers (one job per OS, run in parallel), then publishes
all of it as a single GitHub Release using the `gh` CLI (pre-installed on
GitHub-hosted runners, authenticated with the run's own `GITHUB_TOKEN`).
The release is opened as a draft before any installer finishes building,
so nobody sees a half-built release; it's only made visible (applying the
`draft`/`prerelease` flags below) once every asset is attached.

Trigger it from your machine with the [`gh` CLI](https://cli.github.com/):

```bash
gh workflow run release.yml -f version=v1.0.0
# optional flags:
gh workflow run release.yml -f version=v1.0.0 -f draft=true
gh workflow run release.yml -f version=v1.0.0 -f prerelease=true

# watch it run
gh run watch
```

Or from GitHub: **Actions → Release → Run workflow**, fill in `version`
(e.g. `v1.0.0`), and run it.

When it finishes, the release — with `todo-cli.jar`, the `.tar.gz`/`.zip`
bundle, and the `.exe`/`.pkg`/`.deb` native installers all attached — is
visible at:

```bash
gh release view v1.0.0
```
