# CI tools

This Gradle module holds the small programs the CI workflow runs. It is plain Java with no Minecraft dependency and is not part of the mod jar.

## Tasks

The task is in the `heistcraft tools` group, so `./gradlew tasks --group "heistcraft tools"` lists it.

### showGametestFailures

```bash
./gradlew :tools:ci:showGametestFailures
```

Reads `build/gametest-results.xml`, the JUnit report that `runGametest` writes, and prints one GitHub Actions annotation for each failed gametest:

| In the report | Printed as |
|---|---|
| A test with a `failure` | `::error title=Gametest failed::<test>: <message>` |
| A `skipped` test, which is how an optional test that failed is reported | `::warning title=Optional gametest failed::<test>: <message>` |

Each message is folded onto one line. When the report is missing, cannot be read or has no failures, it prints one line that says so and still succeeds, so it never hides the real failure of the step before it. CI runs it only after `runGametest` fails.
