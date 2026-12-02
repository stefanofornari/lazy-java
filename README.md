# LazyJava

LazyJava is a collection of small Java utilities that make tedious things easier: less boilerplate, safer code.

* **Argument validation by annotation**: `@NonNull`, `@NonBlank` and `@NonEmpty` replace the usual `if (x == null) throw ...`; the checks are woven into the compiled classes at build time.
* **Class-level facilities with `@£`**: annotate a class to get easier ways to work with it. Today that is a static factory method for each public constructor; other class-level facilities will follow.
* **`Safe`**: default methods to write safer code that does something only if an expression is, or is not, null, and to require non-null, non-empty or non-blank values.
* **`FileLogHandler`**: a `java.util.logging` file handler configured entirely from `logging.properties`, to put the log in the places the system defines for application data (with `${dataDir}` and friends), always size-capped.
* **`DotEnv`**: read-only configuration lookup across system properties, environment variables, and `.env` files, with documented precedence and snapshot semantics.
* ... and more to come: the project grows by adding small utilities that remove a recurring chore.

The annotation processor and the Maven plugin are the machinery behind the first two; the runtime helpers (`Safe`, `FileLogHandler`, `DotEnv`) live in `lazyjava-core`.

## Modules

- `lazyjava-annotation` — annotations (`@£` / `@LClass`, `@NonNull`, `@NonBlank`, `@NonEmpty`) and the annotation processor that generates package-level `£` interfaces with static factory methods.
- `lazyjava-core` — core runtime utilities for LazyJava-based code: `Safe`, `ste.lazyjava.logging.FileLogHandler` (JUL file logging configured from `logging.properties`), and `ste.lazyjava.dotenv.DotEnv` / `DefaultDotEnv` (read-only lookup from properties, environment variables, and `.env` files).
- `lazyjava-maven-plugin` — Maven plugin that instruments compiled classes at build time so runtime validation is enforced without manual agent setup.
- `lazyjava-examples` — sample project demonstrating end-to-end usage.

## Documentation

Detailed usage and compatibility guidance is published in the GitHub Pages site:

- [Getting started](https://stefanofornari.github.io/lazy-java/getting-started.html)
- [Requirements and compatibility](https://stefanofornari.github.io/lazy-java/requirements.html)
- [Modules](https://stefanofornari.github.io/lazy-java/modules.html)
- [File log handler](https://stefanofornari.github.io/lazy-java/logging.html)
- [DotEnv configuration](https://stefanofornari.github.io/lazy-java/dotenv.html)
- [`TLDR.md`](TLDR.md) — a short summary of the whole project, for quick readers, LLMs and tools

## Quick start

```xml
<dependency>
    <groupId>com.github.stefanofornari</groupId>
    <artifactId>lazyjava-annotation</artifactId>
    <version>1.0.0</version>
</dependency>
```

Register the Maven plugin and see the full examples in [Getting started](https://stefanofornari.github.io/lazy-java/getting-started.html).

## License

Apache License 2.0
