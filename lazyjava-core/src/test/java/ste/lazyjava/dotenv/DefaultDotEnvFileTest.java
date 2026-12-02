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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

class DefaultDotEnvFileTest {

    @TempDir
    Path directory;

    @Test
    void reads_values_from_the_dot_env_file() throws Exception {
        Files.writeString(directory.resolve(".env"), "API_KEY=abc\n");

        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of(), directory);

        then(dotenv.get("api.key")).contains("abc");
    }

    @Test
    void reads_config_dot_env_when_the_root_file_is_missing() throws Exception {
        Files.createDirectories(directory.resolve("config"));
        Files.writeString(directory.resolve("config").resolve(".env"), "API_KEY=abc\n");

        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of(), directory);

        then(dotenv.get("api.key")).contains("abc");
    }

    @Test
    void root_dot_env_takes_precedence_over_config_dot_env() throws Exception {
        Files.createDirectories(directory.resolve("config"));
        Files.writeString(directory.resolve(".env"), "API_KEY=root\n");
        Files.writeString(directory.resolve("config").resolve(".env"), "API_KEY=config\n");

        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of(), directory);

        then(dotenv.get("api.key")).contains("root");
    }

    @Test
    void environment_takes_precedence_over_default_dot_env_files() throws Exception {
        Files.writeString(directory.resolve(".env"), "API_KEY=file\n");

        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of("API_KEY", "env"), directory);

        then(dotenv.get("api.key")).contains("env");
    }

    @Test
    void named_file_takes_precedence_over_environment() throws Exception {
        final Path namedFile = directory.resolve("named.env");
        Files.writeString(namedFile, "API_KEY=named\n");
        Files.writeString(directory.resolve(".env"), "API_KEY=default\n");
        final Properties properties = new Properties();
        properties.setProperty(DefaultDotEnv.DOTENV_FILE_PROPERTY, namedFile.getFileName().toString());

        final DotEnv dotenv = new DefaultDotEnv(properties, Map.of("API_KEY", "env"), directory);

        then(dotenv.get("api.key")).contains("named");
    }

    @Test
    void system_property_takes_precedence_over_named_file() throws Exception {
        final Path namedFile = directory.resolve("named.env");
        Files.writeString(namedFile, "API_KEY=named\n");
        final Properties properties = new Properties();
        properties.setProperty("api.key", "prop");
        properties.setProperty(DefaultDotEnv.DOTENV_FILE_PROPERTY, namedFile.toString());

        final DotEnv dotenv = new DefaultDotEnv(properties, Map.of(), directory);

        then(dotenv.get("api.key")).contains("prop");
    }

    @Test
    void ignores_missing_default_files() {
        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of(), directory);

        then(dotenv.get("api.key")).isEmpty();
    }

    @Test
    void missing_named_file_throws_with_its_path() {
        final Properties properties = new Properties();
        properties.setProperty(DefaultDotEnv.DOTENV_FILE_PROPERTY, "missing.env");

        thenThrownBy(() -> new DefaultDotEnv(properties, Map.of(), directory))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("missing.env");
    }

    @Test
    void file_values_do_not_include_environment_variables_exposed_by_dotenv_java() throws Exception {
        Files.writeString(directory.resolve(".env"), "API_KEY=abc\n");

        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of(), directory);

        then(dotenv.get("home")).isEmpty();
    }

    @Test
    void reads_file_values_as_a_snapshot() throws Exception {
        final Path file = directory.resolve(".env");
        Files.writeString(file, "API_KEY=before\n");

        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of(), directory);
        Files.writeString(file, "API_KEY=after\n");

        then(dotenv.get("api.key")).contains("before");
    }

    @Test
    void default_constructor_reads_the_named_file_property() throws Exception {
        final Path namedFile = directory.resolve("named.env");
        Files.writeString(namedFile, "API_KEY=named\n");
        final String previous = System.getProperty(DefaultDotEnv.DOTENV_FILE_PROPERTY);
        try {
            System.setProperty(DefaultDotEnv.DOTENV_FILE_PROPERTY, namedFile.toString());

            final DotEnv dotenv = new DefaultDotEnv();

            then(dotenv.get("api.key")).contains("named");
        } finally {
            if (previous == null) {
                System.clearProperty(DefaultDotEnv.DOTENV_FILE_PROPERTY);
            } else {
                System.setProperty(DefaultDotEnv.DOTENV_FILE_PROPERTY, previous);
            }
        }
    }
}
