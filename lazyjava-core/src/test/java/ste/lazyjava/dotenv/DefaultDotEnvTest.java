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

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

class DefaultDotEnvTest {

    @Test
    void reads_a_value_from_system_properties() {
        final Properties properties = new Properties();
        properties.setProperty("api.key", "abc");

        final DotEnv dotenv = new DefaultDotEnv(properties, Map.of());

        then(dotenv.get("api.key")).contains("abc");
    }

    @Test
    void reads_an_environment_variable_using_its_environment_name() {
        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of("API_KEY", "xyz"));

        then(dotenv.get("api.key")).contains("xyz");
    }

    @Test
    void system_property_takes_precedence_over_environment_variable() {
        final Properties properties = new Properties();
        properties.setProperty("api.key", "abc");

        final DotEnv dotenv = new DefaultDotEnv(properties, Map.of("API_KEY", "xyz"));

        then(dotenv.get("api.key")).contains("abc");
    }

    @Test
    void returns_empty_optional_and_default_for_unknown_names() {
        final DotEnv dotenv = new DefaultDotEnv(new Properties(), Map.of());

        then(dotenv.get("other")).isEmpty();
        then(dotenv.get("other", "fallback")).isEqualTo("fallback");
    }

    @Test
    void injected_sources_are_snapshotted_at_construction() {
        final Properties properties = new Properties();
        properties.setProperty("api.key", "abc");
        final Map<String, String> environment = new HashMap<>();
        environment.put("OTHER", "before");

        final DotEnv dotenv = new DefaultDotEnv(properties, environment);
        properties.setProperty("api.key", "def");
        environment.put("OTHER", "after");

        then(dotenv.get("api.key")).contains("abc");
        then(dotenv.get("other")).contains("before");
    }

    @Test
    void default_constructor_snapshots_system_properties() {
        final String property = "lazyjava.dotenv.test.snapshot";
        final String previous = System.getProperty(property);
        try {
            System.setProperty(property, "abc");
            final DotEnv dotenv = new DefaultDotEnv();

            System.setProperty(property, "def");

            then(dotenv.get(property)).contains("abc");
        } finally {
            if (previous == null) {
                System.clearProperty(property);
            } else {
                System.setProperty(property, previous);
            }
        }
    }
}
