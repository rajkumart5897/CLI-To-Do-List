# Desktop GUI

```bash
todo gui
```

opens a desktop window (built with Swing, the Java standard library's GUI
toolkit) in place of running a single command. It's a thin view over the
same `TaskBoard`/`TaskStorage` classes the CLI uses, reading from and
saving to the same `~/.todo-cli/tasks.csv` — so you can freely mix `todo
add ...` from a terminal and the GUI against one task list; each picks up
whatever the other last saved.

## Startup

A brief splash screen (the app name on an indigo gradient, with a thin
progress bar) shows for about a second while the window is being built,
then the main window replaces it.

## Layout

A **top app bar** (title, a show-filter, a live search box and the theme
toggle) sits above a row of contextual text-button actions, which sit
above the task table — presented as a single rounded card — with a status
bar along the bottom and a circular **floating action button** (the `+`,
bottom-right) for adding a task.

- **App bar** — a `Show` filter (`All` / `Pending` / `Completed`), a live
  search box that filters the table by task name as you type, and the
  [theme toggle](#themes).
- **Action row** — `EDIT`, `TOGGLE DONE`, `DELETE`, and `CLEAR COMPLETED`,
  styled as Material "text buttons" (flat, uppercase, colored text) that
  act on whichever row is currently selected.
- **Table card** — one row per task: a checkbox to mark done/undone in
  place, id, name, priority (a colored dot — red/amber/green for
  high/medium/low — beside the label), and due date. Completed tasks are
  struck through and dimmed; overdue tasks get a soft red row tint and a
  red `(overdue)` due date — the same convention the CLI's colored table
  uses. With nothing to show, the card says so instead of sitting blank.
- **FAB** — the floating `+` button in the bottom-right corner opens the
  add-task dialog; this is the primary action, so it gets Material's
  "floating action button" treatment rather than sitting in the toolbar.
- **Status bar** — pending/completed/total counts and the on-disk save
  location.

## Themes

The toggle at the right end of the app bar has three choices:

| Icon | Mode | Behaviour |
|------|------|-----------|
| Sun | **Light** | Always the light palette. |
| Moon | **Dark** | Always the dark palette. |
| Monitor | **System** | Follow the operating system's light/dark setting. |

Switching applies instantly to the window and any open dialog — no
restart. Your choice is remembered in `~/.todo-cli/gui.properties`
(`theme=light|dark|system`); with no saved choice the GUI starts in
**System**.

**System** mode asks the platform itself, because Java has no built-in API
for it, and re-checks every few seconds, so the app follows the OS if it
switches while the window is open (sunset auto-switching, for example):

- **macOS** — `defaults read -g AppleInterfaceStyle`
- **Windows** — the `AppsUseLightTheme` registry value
- **Linux / BSD** — GNOME's `color-scheme` setting (falling back to a
  dark-looking GTK theme name), KDE Plasma's active color scheme, or a
  `GTK_THEME` containing "dark"

If the platform can't be queried (a minimal window manager with none of
those tools), System resolves to light; pick **Dark** explicitly if you
want it.

## Interacting

- **Double-click** a row (outside the checkbox) to edit it.
- **Click the checkbox** to toggle a task done/undone — saved immediately.
- **Delete** / **Backspace** with a row selected removes it (after a
  confirmation dialog).
- **Ctrl/Cmd+N**, or the FAB, opens the add-task dialog.
- **Tab** reaches the filter, search box and theme toggle; with a toggle
  focused, **Left/Right** changes the selection.
- Every change (add, edit, toggle, delete, clear completed) is saved to
  disk right away, using the same atomic write `TaskStorage` already uses
  for the CLI — there's no separate "save" step, and no unsaved state is
  lost if the window is closed.

## Look and feel: Material Design 2

The GUI follows [Material Design 2](https://m2.material.io/design/color/the-color-system.html)'s
color roles and elevation conventions — the version of Material Design
used in `androidx.compose.material`, distinct from the newer Material 3 —
rather than a generic flat theme. The palette is deliberately softer than
Material's stock purple-and-teal: one indigo accent used everywhere (app
bar mark, buttons, selection, FAB, toggles) over low-chroma, slightly
blue-tinted neutrals, so nothing competes for attention.

- **Light**: a cool off-white background, white surfaces, indigo
  `primary` (`#4C5FD5`), the standard role names (`surface`, `error`,
  and their "on" colors), and a hairline outline plus a soft shadow on
  the card.
- **Dark**: following Material's dark-theme guidance — dark grey surfaces
  (`#101319` / `#1A1E27`, not pure black), a lighter, desaturated
  `primary` (`#8C9BFF`) so it keeps contrast without glaring, and
  outlines rather than shadows to separate layers.
- **Typography & buttons**: an uppercase, bold label for every button, in
  the Material `TEXT` / `CONTAINED` / `FAB` button styles.

This is hand-rolled on top of Nimbus (the modern-ish look and feel that
ships with the JDK itself) with plain `Graphics2D` painting for the
shapes — not a third-party library such as FlatLaf or a dedicated
Material-for-Swing package — so the project keeps its "Java standard
library only, no dependencies" property (see the
[top-level readme](../readme.md)). Where Nimbus's own controls looked
dated (gradient checkboxes, chunky scroll bars, a combo box), they're
replaced with small hand-painted ones.

## Source layout

The GUI lives under `src/gui/`, one concern per file, rather than as one
large class:

```
src/gui/
  TodoGui.java            Entry point Main calls for `todo gui`; wires
                           the theme, splash screen and main window together
  MaterialTheme.java        Light/dark palettes and the live theme switch
                             (LAF setup, change listeners, OS watcher),
                             typography, and the elevation/shadow painter
  SystemTheme.java           Asks the OS whether it is in dark mode
  GuiSettings.java            Reads/writes ~/.todo-cli/gui.properties
  MaterialButton.java          TEXT / CONTAINED / FAB button styles
  SegmentedControl.java         Pill-shaped pick-one control (filter, theme
                                 toggle, priority) and its icon glyphs
  MaterialCheckBox.java          The rounded checkbox
  RoundedTextField.java           The search pill and rounded form fields
  ThinScrollBar.java               Slim, themed scroll bar
  SplashScreen.java                 The startup splash
  MainWindow.java                    App bar, action row, table card, FAB,
                                     status bar, and all the user-facing logic
  TaskTableModel.java                 Table model over the shared TaskBoard
  TaskRowRenderer.java                 Row coloring (priority/overdue/done)
  DoneCheckBoxRenderer.java            The done-checkbox column's look
  TaskDialog.java                      The add/edit task dialog
  SimpleDocListener.java                Tiny DocumentListener helper
```

These files have no `package` declaration, same as the rest of `src/` —
it's directory organization for readability, not a Java package
hierarchy, so there's no change to how the project is built or run.

## Requirements

Same as the CLI (JDK 11+), plus a display to show a window on — the GUI
won't start in a headless environment (no X server/Wayland session, no
window manager), e.g. over a plain SSH session without X forwarding or
inside most CI runners. Use the CLI commands there instead.
