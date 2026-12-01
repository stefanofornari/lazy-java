# Project Name: LazyJava Core — DotEnv
**Version:** 0.1.0

## Overall Description
`ste.lazyjava.dotenv.DotEnv` is an interface to read configuration values wherever they are
defined: system properties, environment variables and `.env` files. `ste.lazyjava.dotenv.DefaultDotEnv`
is the base working class that implements it. An application that needs more (a fixed prefix, a limited set of
names) extends the base class; the library itself knows nothing about any
application.

Decisions taken while scoping:
* **Interface plus base class**: `DotEnv` (interface) and `DefaultDotEnv` (working implementation), package `ste.lazyjava.dotenv`; code stays Java 11 compatible like the rest of the module.
* **Names are written as properties** (`api.key`) and are looked for as is. The same name is looked for as the environment variable and `.env` entry in its environment form (upper case, dots become underscores: `API_KEY`).
* **Precedence** (what is given on the command line wins; the first source that has the name is used):
  1. the system property (`-Dapi.key=...`)
  2. the `.env` file named by `-Dlazyjava.dotenv=<file>`
  3. the environment variable
  4. `./.env`
  5. `config/.env`
* **Read only**: `get(name)` returns an `Optional<String>`, `get(name, default)` the default when no source has the name. There is no write access: nothing can change a value, on the instance or in the sources.
* **Everything is read once, when the instance is created**: properties, environment and files are a snapshot, so `get` does not touch the system and needs no permission; changes need a new instance (a restart for an application).
* **Missing files**: `./.env` and `config/.env` are ignored when absent; a file named by `-Dlazyjava.dotenv` that does not exist makes the constructor throw, so a wrong path is never silently ignored.
* **Extension is the way to restrict**: the base class does not restrict names, does not use `doPrivileged` and has no prefix. A subclass can decide which names are kept in the snapshot and how a requested name is looked up, so it can enforce a prefix. Prefixes, permissions and single instances are the subclass's decisions and are not part of this scope.
* **Parsing is left to [dotenv-java](https://github.com/cdimascio/dotenv-java)** (`io.github.cdimascio:dotenv-java`, no dependencies, Java 11): one instance per file, used only for the values declared in the file. `DefaultDotEnv` adds what the library does not have: the system property source, the order of the sources, the `-Dlazyjava.dotenv` file and `config/.env`. The syntax of a `.env` file is the one of the library.

## In-Scope Capabilities
* **Lookup**:
  - [ ] `DotEnv` interface with `get(name)` and `get(name, default)`; `DefaultDotEnv` is the implementation
  - [ ] `get` returns the value from the first source that has the name, in the precedence above
  - [ ] A property name maps to its environment/`.env` form (upper case, dots become underscores)
  - [ ] Properties, environment and files are read once, when the instance is created; `get` does not touch the system
* **`.env` files**:
  - [ ] `./.env`, `config/.env` and the file named by `-Dlazyjava.dotenv` are read when the instance is created
  - [ ] Absent default files are ignored; an absent `-Dlazyjava.dotenv` file makes the constructor throw
  - [ ] The files are parsed with dotenv-java and only the values they declare are used (not the environment it also exposes)
* **Extension**:
  - [ ] `DefaultDotEnv` can be extended: a subclass decides which names are kept in the snapshot and how a requested name is looked up
* **Build & documentation**:
  - [ ] `io.github.cdimascio:dotenv-java` added as a dependency of `lazyjava-core`; code stays Java 11 compatible
  - [ ] The sources, the precedence, how to extend the class are documented in the class Javadoc and in the docs of the module
  - [ ] JUnit 5 + AssertJ tests for each capability above

## Out-of-Scope / Future Enhancements
* Reloading files while running, watching files for changes
* Variable expansion (`${OTHER}`) and any `.env` syntax beyond what dotenv-java supports
* Reporting the line of an invalid entry (the library skips or throws as a whole)
* Using `DotEnv` to resolve the `${...}` tokens of `FileLogHandler` (to be scoped with logging if wanted)
* Prefixes, namespaces, permissions and single shared instances: they belong to the subclass of the application
* Write access of any kind (setting values, persisting them to a `.env` file, the environment or the properties); not needed, so dropped
* Secrets handling (encryption, masking in logs)

## Technical Context & Infrastructure
* **Development Toolchain**: Java 11 (module source/target) + Maven; JUnit 5, AssertJ; `io.github.cdimascio:dotenv-java` 3.2.0 (parser)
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
- interface
- dotenv-java
- lazyjava-core
