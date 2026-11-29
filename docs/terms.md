# Terms

The short, honest version. This is the same text `todo terms` prints
from the binary itself.

This is free, open-source software, provided as-is, with no warranty of
any kind — see [LICENSE](../LICENSE) for the exact legal language
(Apache License 2.0). In particular:

- No uptime, support, or correctness guarantee. You're running this on
  your own machine; back up anything important to you the same way
  you'd back up any other local file.
- `todo auth login` talks directly to Google's or GitHub's own OAuth
  servers, using whichever OAuth app's client id you configured (see
  [oauth-setup.md](oauth-setup.md)). Your use of those providers is
  governed by their own terms of service, not this project's — this app
  is just a client to the standard protocol they already publish.
- This project is not affiliated with, endorsed by, or sponsored by
  Google or GitHub. "Google" and "GitHub" are used here only to name the
  providers this app can optionally authenticate against.
- You're responsible for the OAuth client id/secret you register and
  configure yourself (this project ships none) and for whatever that
  provider's dashboard shows was authorized under your account.

See [privacy.md](privacy.md) (also `todo privacy`) for what data this
app itself stores and sends.
