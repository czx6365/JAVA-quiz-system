package xjtlu.cpt111.assignment.quiz.service;

import xjtlu.cpt111.assignment.quiz.my_model.Score;
import xjtlu.cpt111.assignment.quiz.my_model.Topic;
import xjtlu.cpt111.assignment.quiz.my_util.ScoreUtil;
import java.util.*;

/** In-memory leaderboard index grouped by topic and descending score. */
public class LeaderboardService {
    private final Map<Topic, TreeMap<Integer, List<Score>>> data = new HashMap<>();

    public LeaderboardService() {
        initLeaderboardData();
    }

    private void initLeaderboardData() {
        for (Topic topic : Topic.values()) {
            data.put(topic, new TreeMap<>(Collections.reverseOrder()));
            for (Score score : ScoreUtil.readTopicScores(topic)) {
                updateLeaderboard(score);
            }
        }
    }

    public void updateLeaderboard(Score newScore) {
        TreeMap<Integer, List<Score>> topicData = data.get(newScore.getTopic());
        topicData.values().forEach(list -> list.removeIf(
                score -> score.getUserId().equals(newScore.getUserId())));
        topicData.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        topicData.computeIfAbsent(newScore.getScorePoint(), ignored -> new ArrayList<>()).add(newScore);
    }

    public TreeMap<Integer, List<Score>> getTopicLeaderboard(Topic topic) {
        return data.get(topic);
    }

    public int[] getRecords(String id) {
        int[] records = new int[Topic.values().length];
        for (Topic topic : Topic.values()) {
            TreeMap<Integer, List<Score>> topicData = data.get(topic);
            if (topicData == null) continue;
            for (Map.Entry<Integer, List<Score>> entry : topicData.entrySet()) {
                if (entry.getValue().stream().anyMatch(score -> score.getUserId().equals(id))) {
                    records[topic.ordinal()] = entry.getKey();
                    break;
                }
            }
        }
        return records;
    }
}
