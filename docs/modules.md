# Modules

LazyJava is a multi-module Maven project.

## `lazyjava-annotation`

Provides annotations and the annotation processor:

- `@£` / `@LClass` — mark classes for generated package-level factory interfaces.
- `@NonNull`, `@NonBlank`, `@NonEmpty` — parameter validation annotations used with build-time weaving.

## `lazyjava-core`

Core runtime utilities for LazyJava-based code.

Current implemented API:

- `ste.lazyjava.safe.Safe` (default-method interface)
- `ste.lazyjava.logging.FileLogHandler` (a `java.util.logging` file handler configured entirely from `logging.properties`; see [File log handler](logging.md))
- `ste.lazyjava.dotenv.DotEnv` and `ste.lazyjava.dotenv.DefaultDotEnv` (read-only configuration lookup; see [DotEnv](dotenv.md))

| Capability | Methods |
|---|---|
| Conditional execution | `ifNotNull`, `ifNull` (2-arg/3-arg), `safe` |
| Null validation | `requireNonNull`, `requireFullyNonNull` for arrays and lists |
| String validation | `requireNonEmpty`, `requireNonBlank` |
| Configuration lookup (`DotEnv`) | `get(name)`, `get(name, defaultValue)` |

Validation failures throw `IllegalArgumentException` with parameter-name-based messages.

`FileLogHandler` expands `${dataDir}`, `${cacheDir}`, `${configDir}`, `${application}`, `${env.NAME}` and system properties in the log file pattern, creates the log folder and keeps the log size bounded by default. Details, settings and an example are in [File log handler](logging.md).

`DefaultDotEnv` takes a snapshot of system properties, an optional named dotenv file, environment variables, `./.env`, and `config/.env`, in that precedence order. Lookups use property-style names such as `api.key` (mapped to `API_KEY` for environment variables and dotenv entries); the `DotEnv` interface provides `Optional` and default-value lookups. Subclasses can filter the snapshot or customize name lookup. See [DotEnv](dotenv.md) for details.

## `lazyjava-maven-plugin`

Maven plugin that instruments compiled classes during the build (ByteBuddy-based weaving workflow), so runtime validation annotations can be enforced without manual Java agent setup.

## `lazyjava-examples`

Sample project demonstrating end-to-end usage of annotations, generated factories, and validation.
