/**
 * Plain-text copies of {@code docs/privacy.md} and {@code docs/terms.md},
 * printed by {@code todo privacy} / {@code todo terms} so a person can
 * read them without a browser, from the exact binary they're running.
 * The two {@code docs/*.md} files are the same words for anyone browsing
 * the repo on GitHub; if you edit one, edit the other to match.
 */
final class LegalText {
    private LegalText() {}

    static final String PRIVACY = """
            Privacy -- what this app does and doesn't do with your data

            This is a local, offline-first command-line tool. In its default
            state (never having run 'todo auth login'):

              - Nothing you type is sent anywhere. Tasks live in a plain CSV
                file on your own disk (~/.todo-cli/tasks.csv, or
                $TODO_CLI_HOME if you've set that).
              - There is no telemetry, analytics, or crash reporting of any
                kind. Nothing phones home, ever, for any command.
              - No network request is made by any command except
                'todo auth login'.

            If you run 'todo auth login google' or 'todo auth login github':

              - The ONLY thing this is for is telling two local user
                accounts' task files apart on a shared machine. It is not
                cloud sync -- your tasks are never uploaded to Google,
                GitHub, or anywhere else, before or after logging in.
              - Only identity scopes are requested: your name/email
                (Google) or your public profile (GitHub). This app never
                requests access to your Calendar, Drive, Gmail, repos, or
                anything beyond "who are you".
              - What gets stored locally, in ~/.todo-cli/session.properties
                (permission-restricted to your own account where the
                filesystem supports it): the provider's name, the
                provider's user id, your email/display name if the
                provider gave one, and the time you logged in. That's it.
              - What does NOT get stored, anywhere, ever: your password
                (this app never sees it -- you type it on the provider's
                own site), and the OAuth access token itself. The token is
                used once, in memory, to ask "who is this", then
                discarded -- it is never written to disk, so there's
                nothing here for 'todo auth logout' to revoke on the
                provider's side; it simply deletes the local session file.
              - Your tasks then move to a per-identity file under
                ~/.todo-cli/identities/<provider>/<hash>/tasks.csv, named
                using a one-way hash of your provider id rather than your
                raw id or email, so a directory listing alone doesn't
                reveal who's who.

            Uninstalling: everything this app ever writes lives under one
            directory, ~/.todo-cli (or $TODO_CLI_HOME). Deleting it removes
            every task file, the config file, and the login session --
            nothing is left behind elsewhere on your machine or on any
            server.

            Questions or concerns: open an issue on the project's GitHub
            repository.
            """;

    static final String TERMS = """
            Terms -- the short, honest version

            This is free, open-source software, provided as-is, with no
            warranty of any kind -- see the LICENSE file for the exact
            legal language (Apache License 2.0). In particular:

              - No uptime, support, or correctness guarantee. You're
                running this on your own machine; back up anything
                important to you the same way you'd back up any other
                local file.
              - 'todo auth login' talks directly to Google's or GitHub's
                own OAuth servers, using whichever OAuth app's client id
                you configured (see docs/oauth-setup.md). Your use of
                those providers is governed by their own terms of
                service, not this project's -- this app is just a client
                to the standard protocol they already publish.
              - This project is not affiliated with, endorsed by, or
                sponsored by Google or GitHub. "Google" and "GitHub" are
                used here only to name the providers this app can
                optionally authenticate against.
              - You're responsible for the OAuth client id/secret you
                register and configure yourself (this project ships none)
                and for whatever that provider's dashboard shows was
                authorized under your account.

            See docs/privacy.md (also 'todo privacy') for what data this
            app itself stores and sends.
            """;
}
