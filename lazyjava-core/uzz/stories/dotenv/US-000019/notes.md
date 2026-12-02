# US-000019 implementation notes

## Plan

- Add a protected construction hook that filters the snapshot by logical property name.
- Apply the filter to properties, environment variables, and all dotenv-file sources, and reject lookups outside the allowed names.
- Keep lookup overridable and document how subclasses can add a prefix.
- Cover filtering, prefixed lookup, access outside the prefix, and unchanged base behavior.

## Decisions

- The protected constructor accepts a predicate over property-style names; environment and file keys are mapped to that form before filtering.
- Apply the predicate to requested names too, preventing a differently formatted name from reaching a filtered environment entry.

## Verification

- `mvn -q -Dtest=DefaultDotEnvExtensionTest test` passed.
- `mvn -q test` passed.
