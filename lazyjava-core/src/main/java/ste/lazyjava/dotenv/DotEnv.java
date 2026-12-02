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

import java.util.Optional;

/**
 * Read-only access to configuration values.
 */
public interface DotEnv {

    /**
     * Finds the value for a property-style name.
     *
     * @param name property name, such as {@code api.key}
     * @return the configured value, or an empty optional if it is not defined
     */
    Optional<String> get(String name);

    /**
     * Finds the value for a property-style name, returning a default when it is not defined.
     *
     * @param name property name, such as {@code api.key}
     * @param defaultValue value returned when the name is not defined
     * @return the configured value or {@code defaultValue}
     */
    default String get(final String name, final String defaultValue) {
        return get(name).orElse(defaultValue);
    }
}
