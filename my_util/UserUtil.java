package xjtlu.cpt111.assignment.quiz.my_util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/** CSV-backed user registry utilities. */
public final class UserUtil {
    private static final int MAX_ID_LENGTH = 10;

    private UserUtil() {}

    private static File registryFile() {
        Path registry = ResourcePaths.userRegistry();
        try {
            Path parent = registry.getParent();
            if (parent != null) Files.createDirectories(parent);
            if (Files.notExists(registry)) Files.createFile(registry);
        } catch (IOException e) {
            throw new RuntimeException("Unable to initialize user registry", e);
        }
        return registry.toFile();
    }

    private static Scanner getUserData() {
        try {
            return new Scanner(registryFile());
        } catch (IOException e) {
            throw new RuntimeException("Unable to read user registry", e);
        }
    }

    public static boolean isValidUser(String id, String password) {
        if (id == null || password == null) return false;
        try (Scanner scanner = getUserData()) {
            while (scanner.hasNextLine()) {
                String[] cols = scanner.nextLine().split(",", -1);
                if (cols.length >= 3 && cols[0].equals(id) && cols[2].equals(password)) return true;
            }
        }
        return false;
    }

    public static String getUserName(String id) {
        if (id == null) return null;
        try (Scanner scanner = getUserData()) {
            while (scanner.hasNextLine()) {
                String[] cols = scanner.nextLine().split(",", -1);
                if (cols.length >= 2 && cols[0].equals(id)) return cols[1];
            }
        }
        return null;
    }

    public static boolean isValidID(String id) {
        if (!hasValidIdFormat(id)) return false;
        try (Scanner scanner = getUserData()) {
            while (scanner.hasNextLine()) {
                String[] cols = scanner.nextLine().split(",", -1);
                if (cols.length > 0 && cols[0].equals(id)) return false;
            }
        }
        return true;
    }

    private static boolean hasValidIdFormat(String id) {
        if (id == null || id.trim().isEmpty() || id.length() > MAX_ID_LENGTH) return false;
        if (id.matches(".*[/\\\\:*?<>|,].*")) return false;
        try {
            Paths.get(id + ".csv");
            return true;
        } catch (InvalidPathException e) {
            return false;
        }
    }

    public static void addUser(String id, String name, String password) {
        if (id == null || name == null || password == null
                || id.contains(",") || name.contains(",") || password.contains(",")) {
            throw new IllegalArgumentException("User fields must be non-null and cannot contain commas.");
        }
        try (FileWriter writer = new FileWriter(registryFile(), true)) {
            writer.write(id + "," + name + "," + password + System.lineSeparator());
        } catch (IOException e) {
            throw new RuntimeException("Unable to append user registry", e);
        }
    }
}
