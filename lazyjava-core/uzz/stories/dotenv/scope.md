# Project Name: LazyJava Core — DotEnv
**Version:** 0.1.0

## Overall Description
`ste.lazyjava.dotenv.DotEnv` gives an application one unified, read-only access to its configuration,
wherever it is defined: system properties, environment variables and `.env` files. It is limited to the
namespaces it is created with, so code that is handed an instance can read only the names the owner
of the instance decided to expose.

Decisions taken while scoping:
* **Name and package**: `ste.lazyjava.dotenv.DotEnv`; code stays Java 11 compatible like the rest of the module.
* **Allowed namespaces are given to the constructor** (one or more, e.g. `new DotEnv("uzzo.tools")`). The class has no namespace of its own and knows nothing about any application.
* **A name is the full name, written as a property**: `get("uzzo.tools.api_key")`. The same name is looked for as the environment variable and `.env` entry `UZZO_TOOLS_API_KEY` (upper case, dots become underscores). A name that is not inside an allowed namespace is refused with an `IllegalArgumentException` that names it; it is never looked up.
* **Precedence** (what is given on the command line wins; the first source that has the name is used):
  1. the system property (`-Duzzo.tools.api_key=...`)
  2. the `.env` file named by `-Dlazyjava.dotenv=<file>`
  3. the environment variable
  4. `./.env`
  5. `config/.env`
* **Files are read once, when the instance is created**; changes need a new instance (a restart for an application).
* **Missing files**: `./.env` and `config/.env` are ignored when absent; a file named by `-Dlazyjava.dotenv` that does not exist makes the constructor throw, so a wrong path is never silently ignored.
* **Values the instance can give back**: `get(name)` returns an `Optional<String>` (empty when no source has the name); `get(name, default)` returns the default instead.
* **The instance can be handed to code that is not allowed to read properties or the environment** (e.g. code running under a `SecurityManager` that denies it): the instance reads the properties, the environment and the files on behalf of its creator, with the permissions the creator had when the instance was created. An instance created by code that cannot read them therefore cannot read them either, and a caller cannot widen the namespaces of an existing instance.
* **Minimal `.env` syntax**: `NAME=value` lines, `#` comments and blank lines, an optional leading `export `, and one pair of single or double quotes around the value is removed. No variable expansion, no multi-line values.

## In-Scope Capabilities
* **Lookup**:
  - [ ] `DotEnv` is created with one or more allowed namespaces
  - [ ] `get(name)` and `get(name, default)` return the value from the first source that has the name, in the precedence above
  - [ ] A property name maps to its environment/`.env` form (upper case, dots become underscores)
  - [ ] A name outside the allowed namespaces is refused with an `IllegalArgumentException` and never looked up
* **`.env` files**:
  - [ ] `./.env`, `config/.env` and the file named by `-Dlazyjava.dotenv` are read when the instance is created
  - [ ] Absent default files are ignored; an absent `-Dlazyjava.dotenv` file makes the constructor throw
  - [ ] The minimal syntax above is parsed; a line that is not valid is reported with its file and line number and does not stop the others
* **Use under a restricted caller**:
  - [ ] Reads are done with the permissions of the creator of the instance, not of the caller
* **Build & documentation**:
  - [ ] The sources, the precedence, the namespace rule and the permission behaviour are documented in the class Javadoc and in the docs of the module
  - [ ] JUnit 5 + AssertJ tests for each capability above

## Out-of-Scope / Future Enhancements
* Writing or changing values, reloading files while running, watching files for changes
* Variable expansion (`${OTHER}`), multi-line values, `.env` features beyond the minimal syntax above
* Using `DotEnv` to resolve the `${...}` tokens of `FileLogHandler` (to be scoped with logging if wanted)
* Any application-specific namespace or file name: the owner of the instance decides them
* Secrets handling (encryption, masking in logs)

## Technical Context & Infrastructure
* **Development Toolchain**: Java 11 (module source/target) + Maven; JUnit 5, AssertJ; no new runtime dependency
* **Target Systems/Platforms**: JVM library on the classpath; every platform supported by the JDK
* **Project Reference Docs**:
  - Project Overview: `lazyjava-core/uzz/project/overview.md`
  - Coding Standard: `lazyjava-core/uzz/project/coding_standard.md`
  - Development Framework: `lazyjava-core/uzz/project/development_framework.md`

### Keywords
- scope
- dotenv
- configuration
- environment-variables
- system-properties
- namespace
- lazyjava-core
