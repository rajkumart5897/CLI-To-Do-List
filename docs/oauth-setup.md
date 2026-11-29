# Setting up `todo auth login`

`todo auth login` signs you in with Google or GitHub purely to tell local
users' task files apart (see [privacy.md](privacy.md)) — it does not sync
anything to the cloud. Because of that, and because this is an
open-source project, **no client id or secret ships with the app**: an
OAuth client id baked into public source code isn't really secret, and a
shared client id would mean every user of this tool is indistinguishable
to the provider, which defeats the point. Instead, you register your own
free OAuth app with whichever provider you want to use, and point `todo`
at it once with `todo config`.

This takes a couple of minutes and never requires the app to be
published or reviewed, because it only ever requests identity scopes
(see [privacy.md](privacy.md)) — those are exempt from Google's and
GitHub's app-review processes entirely.

## GitHub

1. Go to **Settings → Developer settings → OAuth Apps → New OAuth App**
   (or directly: <https://github.com/settings/applications/new>).
2. Fill in an application name (anything, e.g. "todo-cli on my-laptop")
   and a homepage URL (anything valid, e.g. your fork's GitHub URL).
   **Authorization callback URL** can be anything too — device flow
   never uses it, but GitHub requires the field to be filled in.
3. After creating it, check the box for **"Enable Device Flow"** on the
   app's settings page (this is off by default).
4. Copy the **Client ID** shown on that page. GitHub's device flow needs
   no client secret.
5. Configure it:

   ```bash
   todo config set auth.github.clientId <your-client-id>
   todo auth login github
   ```

## Google

1. Go to the [Google Cloud Console](https://console.cloud.google.com/),
   create a project if you don't already have one to use.
2. Under **APIs & Services → OAuth consent screen**, configure it with
   an app name, your email as support contact, and keep the scopes at
   their default (don't add Calendar/Drive/etc. — this app never asks
   for them). "Testing" publish status is fine; you don't need to submit
   for verification, since identity-only scopes are exempt.
3. Under **APIs & Services → Credentials → Create Credentials → OAuth
   client ID**, choose application type **"TVs and Limited Input
   devices"** — this is the client type that supports the device flow
   `todo auth login` uses.
4. Copy the **Client ID** and **Client secret** it gives you. (Unlike
   GitHub, Google's device flow does require the client secret in the
   token exchange — see `docs/privacy.md` for exactly how this app
   handles it: it's read from local config, sent directly to Google over
   HTTPS, and never stored anywhere beyond that.)
5. Configure them:

   ```bash
   todo config set auth.google.clientId <your-client-id>
   todo config set auth.google.clientSecret <your-client-secret>
   todo auth login google
   ```

## After logging in

- `todo auth status` shows who you're currently signed in as, and where
  that identity's tasks are stored.
- `todo auth logout` clears the local session (your task file stays put
  on disk either way — logging out just stops `todo` from pointing at
  it until you log back in).
- Both `auth.*.clientId`/`auth.*.clientSecret` are ordinary `todo config`
  keys, so `todo config list` will show them and `todo config unset
  auth.google.clientSecret` removes one if you want to start over.
