# Security policy

## Supported versions

Security fixes are provided for the latest released version of Stoa.

## Reporting a vulnerability

Please do not open a public issue for a suspected vulnerability. Contact the maintainer privately
through the email address on the Stoa JetBrains Marketplace vendor profile and include the affected
version, reproduction steps, and expected impact. Do not include source code or other confidential
project data unless it is required to reproduce the issue.

Stoa has no network client, telemetry, file-content reader, or background worker. Its runtime scope
is limited to visible editor components, horizontal IntelliJ splitters, Swing focus events, and a
short-lived UI timer.
