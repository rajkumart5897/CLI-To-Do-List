# Privacy

What this app does and doesn't do with your data. This is the same text
`todo privacy` prints from the binary itself, in case you're reading it
offline with no copy of the repo handy.

This is a local, offline-first command-line tool. In its default state
(never having run `todo auth login`):

- Nothing you type is sent anywhere. Tasks live in a plain CSV file on
  your own disk (`~/.todo-cli/tasks.csv`, or `$TODO_CLI_HOME` if you've
  set that).
- There is no telemetry, analytics, or crash reporting of any kind.
  Nothing phones home, ever, for any command.
- No network request is made by any command except `todo auth login`.

## If you use `todo auth login`

- The **only** thing this is for is telling two local user accounts'
  task files apart on a shared machine. It is **not** cloud sync — your
  tasks are never uploaded to Google, GitHub, or anywhere else, before or
  after logging in.
- Only identity scopes are requested: your name/email (Google) or your
  public profile (GitHub). This app never requests access to your
  Calendar, Drive, Gmail, repos, or anything beyond "who are you".
- What gets stored locally, in `~/.todo-cli/session.properties`
  (permission-restricted to your own account where the filesystem
  supports it): the provider's name, the provider's user id, your
  email/display name if the provider gave one, and the time you logged
  in. That's it.
- What does **not** get stored, anywhere, ever: your password (this app
  never sees it — you type it on the provider's own site), and the OAuth
  access token itself. The token is used once, in memory, to ask "who is
  this", then discarded — it is never written to disk, so there's
  nothing here for `todo auth logout` to revoke on the provider's side;
  it simply deletes the local session file.
- Your tasks then move to a per-identity file under
  `~/.todo-cli/identities/<provider>/<hash>/tasks.csv`, named using a
  one-way hash of your provider id rather than your raw id or email, so
  a directory listing alone doesn't reveal who's who.

## Uninstalling

Everything this app ever writes lives under one directory, `~/.todo-cli`
(or `$TODO_CLI_HOME`). Deleting it removes every task file, the config
file, and the login session — nothing is left behind elsewhere on your
machine or on any server.

Questions or concerns: open an issue on the project's GitHub repository.
