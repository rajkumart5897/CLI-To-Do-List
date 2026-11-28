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

<<<<<<< HEAD
## Layout

A toolbar of actions sits above a flat table of tasks (colored by
priority, with overdue rows highlighted), and a status bar runs along the
bottom with task counts and the save location.

- **Toolbar** — `+ Add task`, `Edit`, `Toggle done`, `Delete`, and `Clear
  completed`, plus a `Show` filter (`All` / `Pending` / `Completed`) and a
  live search box that filters by task name as you type.
- **Table** — one row per task: a checkbox to mark done/undone in place,
  id, name, priority (color-coded: red/amber/teal for high/medium/low),
  and due date. Completed tasks are struck through and dimmed; overdue
  tasks get a soft red row highlight and a red `(overdue)` due date, the
  same convention the CLI's colored table uses.
=======
## Startup

A brief splash screen (the app name on a purple gradient, with a thin
progress bar) shows for about a second while the window is being built,
then the main window replaces it.

## Layout

A **top app bar** (purple, with the window title, a show-filter, and a
live search box) sits above a row of contextual text-button actions,
which sit above the task table — presented as a single elevated white
card — with a status bar along the bottom and a circular **floating
action button** (the teal `+`, bottom-right) for adding a task.

- **App bar** — title, a `Show` filter (`All` / `Pending` / `Completed`),
  and a live search box that filters the table by task name as you type.
- **Action row** — `EDIT`, `TOGGLE DONE`, `DELETE`, and `CLEAR COMPLETED`,
  styled as Material "text buttons" (flat, uppercase, colored text) that
  act on whichever row is currently selected.
- **Table card** — one row per task: a checkbox to mark done/undone in
  place, id, name, priority (color-coded: red/amber/teal for
  high/medium/low), and due date. Completed tasks are struck through and
  dimmed; overdue tasks get a soft red row tint and a red `(overdue)` due
  date — the same convention the CLI's colored table uses.
- **FAB** — the floating `+` button in the bottom-right corner opens the
  add-task dialog; this is the primary action, so it gets Material's
  "floating action button" treatment rather than sitting in the toolbar.
>>>>>>> bd3b0e2 (Adding material gui)
- **Status bar** — pending/completed/total counts and the on-disk save
  location.

## Interacting

- **Double-click** a row (outside the checkbox) to edit it.
- **Click the checkbox** to toggle a task done/undone — saved immediately.
- **Delete** / **Backspace** with a row selected removes it (after a
  confirmation dialog).
<<<<<<< HEAD
- **Ctrl/Cmd+N** opens the add-task dialog from anywhere in the window.
=======
- **Ctrl/Cmd+N**, or the FAB, opens the add-task dialog.
>>>>>>> bd3b0e2 (Adding material gui)
- Every change (add, edit, toggle, delete, clear completed) is saved to
  disk right away, using the same atomic write `TaskStorage` already uses
  for the CLI — there's no separate "save" step, and no unsaved state is
  lost if the window is closed.

<<<<<<< HEAD
## Look and feel

The window uses a small, hand-rolled flat theme (a light background, a
single indigo accent color, flat pill-shaped buttons, subtle row
striping) layered on top of Nimbus — the modern-ish look and feel that
ships with the JDK itself — rather than pulling in a third-party library
such as FlatLaf. That keeps the project's "Java standard library only, no
dependencies" property intact (see the [top-level readme](../readme.md))
while still giving the GUI a current look rather than the dated default
Swing/Metal theme.
=======
## Look and feel: Material Design 2

The GUI follows [Material Design 2](https://m2.material.io/design/color/the-color-system.html)'s
color roles and elevation conventions — the version of Material Design
used in `androidx.compose.material`, distinct from the newer Material 3 —
rather than a generic flat theme:

- **Color roles**: a purple `primary` (`#6200EE`) for the app bar and
  text-button accents, a teal `secondary` (`#03DAC6`) for the FAB, a white
  `surface` for the card and dialogs, and the standard `error` red
  (`#B00020`) for destructive actions and overdue dates.
- **Elevation**: the app bar, the table card, and the FAB each cast a
  soft drop shadow approximating their real Material elevation (4dp,
  2dp/1dp, and 6dp→8dp on hover, respectively), rather than flat borders.
- **Typography & buttons**: an uppercase, bold, letter-spaced label for
  every button, in the Material `TEXT` / `CONTAINED` / `FAB` button
  styles.

This is hand-rolled on top of Nimbus (the modern-ish look and feel that
ships with the JDK itself) with plain `Graphics2D` painting for the
shadows and shapes — not a third-party library such as FlatLaf or a
dedicated Material-for-Swing package — so the project keeps its "Java
standard library only, no dependencies" property (see the
[top-level readme](../readme.md)) while still following a real, named
design system instead of an ad hoc one.

## Source layout

The GUI lives under `src/gui/`, one concern per file, rather than as one
large class:

```
src/gui/
  TodoGui.java            Entry point Main calls for `todo gui`; wires
                           the theme, splash screen and main window together
  MaterialTheme.java        Color roles, typography, LAF setup, and the
                             elevation/drop-shadow painter
  MaterialButton.java        TEXT / CONTAINED / FAB button styles
  RoundedTextField.java       The pill-shaped search box
  SplashScreen.java            The startup splash
  MainWindow.java                App bar, action row, table card, FAB,
                                 status bar, and all the user-facing logic
  TaskTableModel.java             Table model over the shared TaskBoard
  TaskRowRenderer.java             Row coloring (priority/overdue/done)
  DoneCheckBoxRenderer.java        The done-checkbox column's look
  TaskDialog.java                  The add/edit task dialog
  SimpleDocListener.java            Tiny DocumentListener helper
```

These files have no `package` declaration, same as the rest of `src/` —
it's directory organization for readability, not a Java package
hierarchy, so there's no change to how the project is built or run.
>>>>>>> bd3b0e2 (Adding material gui)

## Requirements

Same as the CLI (JDK 11+), plus a display to show a window on — the GUI
won't start in a headless environment (no X server/Wayland session, no
window manager), e.g. over a plain SSH session without X forwarding or
inside most CI runners. Use the CLI commands there instead.
