# Security policy

## Supported versions

IndentScope is distributed as a free plugin through JetBrains Marketplace. Security fixes are prepared for the latest
published minor version; older releases may not receive backports.

| Version | Supported |
| --- | --- |
| Latest 1.x release | Yes |
| Older 1.x releases | No |

## Reporting a vulnerability

Please do not open a public issue for a security problem. Report it privately through
[GitHub Security Advisories](https://github.com/angelf015/IndentScope/security/advisories/new) with:

- the affected plugin and IDE versions;
- the operating system;
- a description of the impact;
- reproduction steps or a proof of concept;
- any suggested fix.

You should receive an acknowledgement within a few days. Once the report is confirmed, a fix is prepared and the advisory
is published after a release is available. Please allow reasonable time for a coordinated disclosure.

## Scope

IndentScope runs entirely inside the IDE and does not open network connections, start external processes or collect
telemetry. Reports about the plugin descriptor, dependency confusion, unsafe deserialization, path handling or secret
leaks in build artifacts are in scope.
