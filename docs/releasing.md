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

## CI builds

[`.github/workflows/build.yml`](../.github/workflows/build.yml) runs on
every push and pull request to `main`. It compiles the sources, packages
`todo-cli.jar`, assembles the installable `.tar.gz`/`.zip` bundle described
above, and uploads all three as workflow run artifacts (Actions tab →
the run → **Artifacts**). It never publishes a GitHub Release.

## Cutting a release

[`.github/workflows/release.yml`](../.github/workflows/release.yml) is
**manual only** (`workflow_dispatch`) — nothing is ever released
automatically on push. It builds the same bundle as above and publishes it
as a GitHub Release using the `gh` CLI (pre-installed on GitHub-hosted
runners, authenticated with the run's own `GITHUB_TOKEN`).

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

When it finishes, the release (with `todo-cli.jar`, the `.tar.gz` and the
`.zip` attached) is visible at:

```bash
gh release view v1.0.0
```
