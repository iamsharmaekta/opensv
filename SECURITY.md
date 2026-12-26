# Security policy

## Supported versions

The current `main` development line is the supported version. Security fixes land on `main`.

## Reporting a vulnerability

Do not open a public issue for a vulnerability.

Email the maintainers through the contact on the repository profile, or use GitHub private vulnerability reporting when it is enabled.

Include:

- affected component
- reproduction steps
- impact
- any suggested fix

You should receive an acknowledgement within 7 days.

The control-plane security model is described in [docs/concepts/security.md](docs/concepts/security.md).

## Handling secrets

- Use environment variables. See `.env.example`.
- Never commit `.env`, passwords, or tokens.
- Do not log request credentials or database passwords.
- Do not expose WireMock `/__admin` endpoints to browsers or the public internet.
- Change the seeded `local@opensv.dev` password before any shared deployment.
- Session cookies are HTTP-only. Put TLS in front of any non-local deployment.
