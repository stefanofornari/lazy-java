# Project Name: LazyJava Core — DotEnv
**Version:** 0.1.0

## Overall Description
`ste.lazyjava.dotenv.DotEnv` is an interface to read and write configuration values wherever they are
defined: system properties, environment variables and `.env` files. `ste.lazyjava.dotenv.DefaultDotEnv`
is the base working class that implements it. An application that needs more (a fixed prefix, a single
shared instance, special permissions) extends the base class; the library itself knows nothing about any
application.

Decisions taken while scoping:
* **Interface plus base class**: `DotEnv` (interface) and `DefaultDotEnv` (working implementation), package `ste.lazyjava.dotenv`; code stays Java 11 compatible like the rest of the module.
* **Names are written as properties** (`api.key`) and are looked for as is. The same name is looked for as the environment variable and `.env` entry in its environment form (upper case, dots become underscores: `API_KEY`).
* **Precedence** (what is given on the command line wins; the first source that has the name is used):
  1. a value set on the instance with `set` (see below)
  2. the system property (`-Dapi.key=...`)
  3. the `.env` file named by `-Dlazyjava.dotenv=<file>`
  4. the environment variable
  5. `./.env`
  6. `config/.env`
* **Read and write**: `get(name)` returns an `Optional<String>`, `get(name, default)` the default when no source has the name, `set(name, value)` keeps a value on the instance. Values are kept in memory only: nothing is written to the environment, the properties or any file, and a new instance does not see them.
* **Files are read once, when the instance is created**; changes need a new instance (a restart for an application).
* **Missing files**: `./.env` and `config/.env` are ignored when absent; a file named by `-Dlazyjava.dotenv` that does not exist makes the constructor throw, so a wrong path is never silently ignored.
* **Extension is the way to restrict and to grant**: the base class does not restrict names, does not use `doPrivileged` and has no prefix. Its read and write operations can be overridden, so a subclass can enforce a prefix, hand out a single shared instance, or read on behalf of a trusted owner. Those are the subclass's decisions and are not part of this scope.
* **Minimal `.env` syntax**: `NAME=value` lines, `#` comments and blank lines, an optional leading `export `, and one pair of single or double quotes around the value is removed. No variable expansion, no multi-line values.

## In-Scope Capabilities
* **Lookup**:
  - [ ] `DotEnv` interface with `get(name)`, `get(name, default)` and `set(name, value)`; `DefaultDotEnv` is the implementation
  - [ ] `get` returns the value from the first source that has the name, in the precedence above
  - [ ] A property name maps to its environment/`.env` form (upper case, dots become underscores)
  - [ ] `set` keeps the value on the instance only and takes precedence over every other source
* **`.env` files**:
  - [ ] `./.env`, `config/.env` and the file named by `-Dlazyjava.dotenv` are read when the instance is created
  - [ ] Absent default files are ignored; an absent `-Dlazyjava.dotenv` file makes the constructor throw
  - [ ] The minimal syntax above is parsed; a line that is not valid is reported with its file and line number and does not stop the others
* **Extension**:
  - [ ] `DefaultDotEnv` can be extended: its read and write operations can be overridden, and its constructor can be called from a subclass
* **Build & documentation**:
  - [ ] The sources, the precedence, `set` and how to extend the class are documented in the class Javadoc and in the docs of the module
  - [ ] JUnit 5 + AssertJ tests for each capability above

## Out-of-Scope / Future Enhancements
* Reloading files while running, watching files for changes
* Variable expansion (`${OTHER}`), multi-line values, `.env` features beyond the minimal syntax above
* Using `DotEnv` to resolve the `${...}` tokens of `FileLogHandler` (to be scoped with logging if wanted)
* Prefixes, namespaces, permissions and single shared instances: they belong to the subclass of the application
* Persisting values (writing to a `.env` file, the environment or the properties)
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
- interface
- lazyjava-core
