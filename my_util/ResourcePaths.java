package xjtlu.cpt111.assignment.quiz.my_util;

import java.nio.file.Path;

/**
 * Centralized resource-path configuration for the quiz application.
 *
 * <p>The resource root can be configured with the JVM system property
 * {@code quiz.resource.root} or the {@code QUIZ_RESOURCE_ROOT} environment
 * variable. If neither is set, the original coursework layout is used.</p>
 */
public final class ResourcePaths {
    private static final String ROOT_PROPERTY = "quiz.resource.root";
    private static final String ROOT_ENV = "QUIZ_RESOURCE_ROOT";
    private static final Path DEFAULT_ROOT = Path.of("assignment1_quizSystem", "resources");

    private ResourcePaths() {
    }

    public static Path root() {
        String configured = System.getProperty(ROOT_PROPERTY);
        if (configured == null || configured.isBlank()) {
            configured = System.getenv(ROOT_ENV);
        }
        return (configured == null || configured.isBlank())
                ? DEFAULT_ROOT
                : Path.of(configured).normalize();
    }

    public static Path questionsBank() {
        return root().resolve("questionsBank");
    }

    public static Path userRegistry() {
        return root().resolve("users.csv");
    }

    public static Path scoreUsers() {
        return root().resolve("scores").resolve("users");
    }

    public static Path scoreTopics() {
        return root().resolve("scores").resolve("topic");
    }
}
