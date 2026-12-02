# US-000017 implementation notes

## Plan

- Add the `DotEnv` read-only interface and `DefaultDotEnv` in `ste.lazyjava.dotenv`.
- Snapshot properties and environment variables at construction; provide an injectable constructor for deterministic tests.
- Cover property lookup, environment-name conversion, precedence, default values, and snapshot behavior.
- No dependency or file-format changes are needed for this story.

## Decisions

- Environment names are formed by replacing dots with underscores and uppercasing with `Locale.ROOT`.
- Keep properties and environment as separate immutable snapshots so property precedence stays explicit.

## Verification

- `mvn -q -Dtest=DefaultDotEnvTest test` passed.
- `mvn -q test` passed.
