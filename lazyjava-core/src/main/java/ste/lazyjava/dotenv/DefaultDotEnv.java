/*
 * Copyright 2026 the original author or authors from the lazy-java project
 * (https://github.com/stefanofornari/lazy-java).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ste.lazyjava.dotenv;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvEntry;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Predicate;

/**
 * Resolves configuration values from a snapshot of system properties, dotenv files, and
 * environment variables. Sources are checked in this order: system properties, the file named by
 * {@code lazyjava.dotenv}, environment variables, {@code ./.env}, then {@code config/.env}.
 * Subclasses can filter the snapshot with a predicate and override {@link #get(String)} to change
 * how requested names are looked up. The predicate receives property-style names such as
 * {@code app.key}; the base class does not add a prefix or namespace.
 */
public class DefaultDotEnv implements DotEnv {

    /** System property containing the path to an additional dotenv file. */
    public static final String DOTENV_FILE_PROPERTY = "lazyjava.dotenv";

    private final Map<String, String> properties;
    private final Map<String, String> namedFile;
    private final Map<String, String> environment;
    private final Map<String, String> localFile;
    private final Map<String, String> configFile;
    private final Predicate<String> includedName;

    /**
     * Creates a snapshot of the current system properties, environment variables, and dotenv files.
     *
     * @throws IllegalArgumentException if the file named by {@link #DOTENV_FILE_PROPERTY} is missing
     */
    public DefaultDotEnv() {
        this(name -> true);
    }

    /**
     * Creates a snapshot of the current sources, keeping only names accepted by the predicate.
     * Names passed to the predicate are property-style names such as {@code app.key}.
     *
     * @param includedName predicate deciding which names are kept in the snapshot
     * @throws IllegalArgumentException if the file named by {@link #DOTENV_FILE_PROPERTY} is missing
     */
    protected DefaultDotEnv(final Predicate<String> includedName) {
        this(System.getProperties(), System.getenv(), Paths.get(""), includedName);
    }

    /**
     * Creates a snapshot from the supplied properties and environment variables without reading
     * dotenv files. This constructor is useful for deterministic tests.
     *
     * @param properties property source
     * @param environment environment-variable source
     */
    public DefaultDotEnv(final Properties properties, final Map<String, String> environment) {
        this(properties, environment, name -> true);
    }

    /**
     * Creates a snapshot from the supplied properties and environment, keeping only accepted names.
     * Names passed to the predicate are property-style names such as {@code app.key}.
     *
     * @param properties property source
     * @param environment environment-variable source
     * @param includedName predicate deciding which names are kept in the snapshot
     */
    protected DefaultDotEnv(
        final Properties properties,
        final Map<String, String> environment,
        final Predicate<String> includedName
    ) {
        this(
            propertySnapshot(properties),
            environmentSnapshot(environment),
            FileSources.empty(),
            includedName
        );
    }

    /**
     * Creates a snapshot using the supplied sources and dotenv files under the given directory.
     *
     * @param properties property source
     * @param environment environment-variable source
     * @param workingDirectory directory containing the default dotenv files
     */
    DefaultDotEnv(
        final Properties properties,
        final Map<String, String> environment,
        final Path workingDirectory
    ) {
        this(properties, environment, workingDirectory, name -> true);
    }

    private DefaultDotEnv(
        final Properties properties,
        final Map<String, String> environment,
        final Path workingDirectory,
        final Predicate<String> includedName
    ) {
        this(
            propertySnapshot(properties),
            environmentSnapshot(environment),
            workingDirectory,
            includedName
        );
    }

    private DefaultDotEnv(
        final Map<String, String> properties,
        final Map<String, String> environment,
        final Path workingDirectory,
        final Predicate<String> includedName
    ) {
        this(
            properties,
            environment,
            fileSources(properties, workingDirectory),
            includedName
        );
    }

    private DefaultDotEnv(
        final Map<String, String> properties,
        final Map<String, String> environment,
        final FileSources files,
        final Predicate<String> includedName
    ) {
        Objects.requireNonNull(includedName, "includedName");
        this.includedName = includedName;
        this.properties = filtered(properties, includedName, false);
        this.namedFile = filtered(files.namedFile, includedName, true);
        this.environment = filtered(environment, includedName, true);
        this.localFile = filtered(files.localFile, includedName, true);
        this.configFile = filtered(files.configFile, includedName, true);
    }

    @Override
    public Optional<String> get(final String name) {
        if (!includedName.test(name)) {
            return Optional.empty();
        }

        final String property = properties.get(name);
        if (property != null) {
            return Optional.of(property);
        }

        final String key = environmentName(name);
        final String namedValue = namedFile.get(key);
        if (namedValue != null) {
            return Optional.of(namedValue);
        }

        final String environmentValue = environment.get(key);
        if (environmentValue != null) {
            return Optional.of(environmentValue);
        }

        final String localValue = localFile.get(key);
        if (localValue != null) {
            return Optional.of(localValue);
        }
        return Optional.ofNullable(configFile.get(key));
    }

    private static Map<String, String> propertySnapshot(final Properties source) {
        final Map<String, String> snapshot = new HashMap<>();
        for (String name : source.stringPropertyNames()) {
            snapshot.put(name, source.getProperty(name));
        }
        return Collections.unmodifiableMap(snapshot);
    }

    private static Map<String, String> environmentSnapshot(final Map<String, String> source) {
        return Collections.unmodifiableMap(new HashMap<>(source));
    }

    private static Map<String, String> filtered(
        final Map<String, String> source,
        final Predicate<String> includedName,
        final boolean environmentName
    ) {
        final Map<String, String> snapshot = new HashMap<>();
        for (Map.Entry<String, String> entry : source.entrySet()) {
            final String name = environmentName ? propertyName(entry.getKey()) : entry.getKey();
            if (includedName.test(name)) {
                snapshot.put(entry.getKey(), entry.getValue());
            }
        }
        return Collections.unmodifiableMap(snapshot);
    }

    private static FileSources fileSources(final Map<String, String> properties, final Path directory) {
        final Path workingDirectory = directory.toAbsolutePath().normalize();
        final String namedPath = properties.get(DOTENV_FILE_PROPERTY);
        final Map<String, String> namedFile = namedPath == null
            ? Collections.emptyMap()
            : fileEntries(resolve(workingDirectory, namedPath), true);

        return new FileSources(
            namedFile,
            fileEntries(workingDirectory.resolve(".env"), false),
            fileEntries(workingDirectory.resolve("config").resolve(".env"), false)
        );
    }

    private static Path resolve(final Path directory, final String path) {
        final Path candidate = Paths.get(path);
        return (candidate.isAbsolute() ? candidate : directory.resolve(candidate)).normalize();
    }

    private static Map<String, String> fileEntries(final Path file, final boolean required) {
        if (!Files.exists(file)) {
            if (required) {
                throw new IllegalArgumentException("Dotenv file does not exist: " + file);
            }
            return Collections.emptyMap();
        }
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Dotenv path is not a file: " + file);
        }

        final Dotenv dotenv = Dotenv.configure()
            .directory(file.toAbsolutePath().getParent().toString())
            .filename(file.getFileName().toString())
            .load();
        final Map<String, String> values = new HashMap<>();
        for (DotenvEntry entry : dotenv.entries(Dotenv.Filter.DECLARED_IN_ENV_FILE)) {
            values.put(entry.getKey(), entry.getValue());
        }
        return Collections.unmodifiableMap(values);
    }

    private static String environmentName(final String name) {
        return name.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static String propertyName(final String name) {
        return name.toLowerCase(Locale.ROOT).replace('_', '.');
    }

    private static final class FileSources {

        private final Map<String, String> namedFile;
        private final Map<String, String> localFile;
        private final Map<String, String> configFile;

        private FileSources(
            final Map<String, String> namedFile,
            final Map<String, String> localFile,
            final Map<String, String> configFile
        ) {
            this.namedFile = namedFile;
            this.localFile = localFile;
            this.configFile = configFile;
        }

        private static FileSources empty() {
            return new FileSources(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap()
            );
        }
    }
}
