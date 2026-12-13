package com.samtche.lastonthemoon.testsupport;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Locates repository files from tests. Gradle passes the project directory as a system property,
 * because the working directory of the ModDevGradle unit test runtime is not the repository root.
 */
public final class ProjectFiles {
    private ProjectFiles() {
    }

    public static Path root() {
        String configured = System.getProperty("lastonthemoon.projectDir");
        Path root = configured != null ? Path.of(configured) : Path.of("").toAbsolutePath();
        if (!Files.isRegularFile(root.resolve("gradle.properties"))) {
            throw new IllegalStateException("Could not find the project root (looked at " + root
                    + "). Run the tests through Gradle or set -Dlastonthemoon.projectDir.");
        }
        return root;
    }

    public static Path resolve(String relative) {
        return root().resolve(relative);
    }
}
