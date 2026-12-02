# US-000018 implementation notes

## Plan

- Add dotenv-java 3.2.0 and parse each configured file once during construction.
- Preserve the specified precedence across properties, named file, environment, `.env`, and `config/.env`.
- Inject a working directory for hermetic file tests; keep the existing properties/environment constructor deterministic.
- Test file precedence, missing-file behavior, and exclusion of environment entries exposed by dotenv-java.

## Decisions

- Use dotenv-java's `DECLARED_IN_ENV_FILE` entries filter so file sources never inherit host environment values.
- Resolve relative named-file paths against the injected working directory.

## Verification

- `mvn -q -Dtest=DefaultDotEnvFileTest test` passed.
- `mvn -q -Dtest=DefaultDotEnvTest,DefaultDotEnvFileTest test` passed.
- `mvn -q test` passed.
