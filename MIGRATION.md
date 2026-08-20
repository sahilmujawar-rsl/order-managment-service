# Gradle to Bazel Migration

This document captures the migration steps and verification performed for the order management service.

## Summary

The project was migrated from Gradle to Bazel while keeping the application behavior unchanged. The service continues to use an H2 in-memory database and the Spring Boot application remains intact.

## Migration steps

1. Installed Bazelisk locally for the current machine architecture.
2. Added Bazel workspace files:
   - `WORKSPACE`
   - `MODULE.bazel`
   - `BUILD.bazel`
3. Added Maven dependencies required by the Spring Boot app to the Bazel module using `rules_jvm_external`.
4. Added the Java app target and test target in Bazel:
   - `//:order_management_service`
   - `//:order_management_service_tests`
5. Kept the application code unchanged, since no refactor was required for the migration.
6. Removed Gradle-specific files that were no longer needed for the Bazel-based project.
7. Removed generated local artifacts such as Gradle cache, IDE metadata, and Bazel symlinks from the repo root to keep the repo source-only.

## Key Bazel configuration

### `WORKSPACE`
Defines the Bazel workspace.

### `MODULE.bazel`
Configures the Bazel module and declares Maven dependencies for:
- Spring Boot
- Spring Web
- Spring Validation
- Spring JDBC
- H2 database
- JUnit

### `BUILD.bazel`
Defines the Java library, Java binary, and Java test targets used to build and test the project.

## Verification steps

The following commands can be used after migration to validate the project:

```bash
/usr/local/bin/bazel test //... --test_output=errors
```

```bash
/usr/local/bin/bazel build //:order_management_service
```

```bash
/usr/local/bin/bazel run //:order_management_service
```

```bash
curl http://localhost:8080/api/orders
```

### Results
- Bazel tests passed successfully.
- Bazel app build succeeded.
- The application starts successfully with the H2 in-memory database configuration.
- The API responds on `http://localhost:8080/api/orders`.

## Notes

- `bazel-bin`, `bazel-out`, `bazel-testlogs`, and similar generated directories are Bazel output artifacts and are not source files.
- They were intentionally removed from the repository root to keep the repo clean and source-focused.
- These artifacts are regenerated automatically whenever Bazel runs.
