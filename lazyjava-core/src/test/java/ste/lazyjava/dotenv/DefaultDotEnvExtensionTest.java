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

import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

class DefaultDotEnvExtensionTest {

    @Test
    void subclass_can_limit_the_names_kept_in_the_snapshot() {
        final Properties properties = new Properties();
        properties.setProperty("app.key", "abc");
        properties.setProperty("other.key", "xyz");

        final DotEnv dotenv = new FilteredDotEnv(properties);

        then(dotenv.get("app.key")).contains("abc");
        then(dotenv.get("other.key")).isEmpty();
    }

    @Test
    void subclass_can_change_how_requested_names_are_looked_up() {
        final Properties properties = new Properties();
        properties.setProperty("app.key", "abc");

        final DotEnv dotenv = new PrefixedDotEnv(properties);

        then(dotenv.get("key")).contains("abc");
    }

    @Test
    void prefixed_subclass_cannot_reach_names_outside_its_prefix() {
        final Properties properties = new Properties();
        properties.setProperty("other.key", "xyz");

        final DotEnv dotenv = new PrefixedDotEnv(properties);

        then(dotenv.get("other.key")).isEmpty();
    }

    @Test
    void filter_also_rejects_names_that_alias_a_kept_environment_variable() {
        final FilteredDotEnv dotenv = new FilteredDotEnv(new Properties(), Map.of("APP_KEY", "secret"));

        then(dotenv.get("app_key")).isEmpty();
        then(dotenv.get("app.key")).contains("secret");
    }

    @Test
    void base_class_looks_up_names_without_a_prefix() {
        final Properties properties = new Properties();
        properties.setProperty("other.key", "xyz");

        final DotEnv dotenv = new DefaultDotEnv(properties, Map.of());

        then(dotenv.get("other.key")).contains("xyz");
    }

    private static class FilteredDotEnv extends DefaultDotEnv {

        private FilteredDotEnv(final Properties properties, final Map<String, String> environment) {
            super(properties, environment, name -> name.startsWith("app."));
        }

        private FilteredDotEnv(final Properties properties) {
            this(properties, Map.of());
        }
    }

    private static class PrefixedDotEnv extends DefaultDotEnv {

        private PrefixedDotEnv(final Properties properties) {
            super(properties, Map.of(), name -> name.startsWith("app."));
        }

        @Override
        public Optional<String> get(final String name) {
            return super.get("app." + name);
        }
    }
}
