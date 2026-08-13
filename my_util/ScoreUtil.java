package xjtlu.cpt111.assignment.quiz.my_util;

import xjtlu.cpt111.assignment.quiz.my_model.Score;
import xjtlu.cpt111.assignment.quiz.my_model.Topic;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** File-backed score persistence for user history and topic leaderboards. */
public final class ScoreUtil {
    private ScoreUtil() {}

    public static void createFile(String id) {
        try {
            Files.createDirectories(ResourcePaths.scoreUsers());
            Path userHistory = userHistoryPath(id);
            if (Files.notExists(userHistory)) {
                Files.createFile(userHistory);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to create score history for user " + id, e);
        }
    }

    public static Score[] getRecent(String id, int recentCount) {
        if (recentCount < 0) {
            throw new IllegalArgumentException("recentCount cannot be negative");
        }

        Score[] recentScores = new Score[recentCount];
        Path userHistory = userHistoryPath(id);
        if (Files.notExists(userHistory)) {
            return recentScores;
        }

        List<String> recentLines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(userHistory, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (recentCount == 0) continue;
                if (recentLines.size() == recentCount) {
                    recentLines.remove(0);
                }
                recentLines.add(line);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading user score history", e);
        }

        int index = 0;
        for (int i = recentLines.size() - 1; i >= 0; i--) {
            String[] data = recentLines.get(i).split(",", -1);
            if (data.length < 2) continue;
            try {
                recentScores[index++] = new Score(
                        Topic.valueOf(data[0]),
                        Integer.parseInt(data[1])
                );
            } catch (IllegalArgumentException ignored) {
                // Skip malformed historical rows while preserving valid entries.
            }
        }
        return recentScores;
    }

    public static List<Score> readTopicScores(Topic topic) {
        List<Score> records = new ArrayList<>();
        Path topicFile = topicScorePath(topic);
        if (Files.notExists(topicFile)) {
            return records;
        }

        try (BufferedReader reader = Files.newBufferedReader(topicFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",", -1);
                if (values.length < 3) continue;
                try {
                    records.add(new Score(topic, Integer.parseInt(values[2]), values[0], values[1]));
                } catch (NumberFormatException ignored) {
                    // Ignore malformed score rows rather than failing the leaderboard.
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading scores for topic: " + topic, e);
        }
        return records;
    }

    public static void saveScore(String id, String name, List<Score> newScores) {
        if (newScores == null || newScores.isEmpty()) {
            return;
        }

        try {
            Files.createDirectories(ResourcePaths.scoreUsers());
            Files.createDirectories(ResourcePaths.scoreTopics());

            try (BufferedWriter userWriter = appendWriter(userHistoryPath(id))) {
                for (Score score : newScores) {
                    userWriter.write(score.getTopic() + "," + score.getScorePoint());
                    userWriter.newLine();

                    try (BufferedWriter topicWriter = appendWriter(topicScorePath(score.getTopic()))) {
                        topicWriter.write(id + "," + name + "," + score.getScorePoint());
                        topicWriter.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to save quiz scores", e);
        }
    }

    private static BufferedWriter appendWriter(Path path) throws IOException {
        return Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    private static Path userHistoryPath(String id) {
        return ResourcePaths.scoreUsers().resolve(id + ".csv");
    }

    private static Path topicScorePath(Topic topic) {
        return ResourcePaths.scoreTopics().resolve("scores_" + topic.getFileNamePart() + ".csv");
    }
}
