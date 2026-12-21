# Event Registration System (Q1)

Small Java 17 / Maven project that registers participants for conference sessions concurrently.

| Module (package) | Responsibility |
|---|---|
| `participant` | Validated `Participant` value object |
| `session` | `Session` (seat capacity, lock-protected) and `SessionManager` |
| `records` | `RecordBook`, append-only registration records |
| `registration` | `RegistrationService`, the business rule that ties the modules together |
| `processing` | Producer-consumer `RegistrationProcessor` (bounded queue, worker pool, `CompletableFuture`) |

```
mvn clean package      # compile, run tests, build target/event-registration-1.0.0.jar
java -jar target/event-registration-1.0.0.jar   # concurrent demo
mvn pmd:check          # static analysis (pmd-ruleset.xml)
```
CI: `.github/workflows/maven.yml` builds and tests on every push.

[![Java CI with Maven](https://github.com/Ammmaarrr/event-registration-system/actions/workflows/maven.yml/badge.svg)](https://github.com/Ammmaarrr/event-registration-system/actions/workflows/maven.yml)
