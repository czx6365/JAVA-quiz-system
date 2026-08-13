package xjtlu.cpt111.assignment.quiz.service;

import xjtlu.cpt111.assignment.quiz.my_model.Score;
import xjtlu.cpt111.assignment.quiz.my_model.Topic;
import xjtlu.cpt111.assignment.quiz.my_model.User;
import xjtlu.cpt111.assignment.quiz.my_util.ScoreUtil;
import java.util.*;

/** In-memory session state backed by score persistence. */
public final class UserService {
    private static final int RECENT_SCORE_COUNT = 3;
    private static final Object SHUTDOWN_HOOK_LOCK = new Object();

    private static User currentUser;
    private static int[] records;
    private static Score[] recentScores;
    private static List<Score> newScores;
    private static LeaderboardService leaderboardData;
    private static boolean shutdownHookRegistered;

    private UserService() {}

    public static void login(User user) {
        currentUser = user;
        newScores = new ArrayList<>();
        recentScores = ScoreUtil.getRecent(currentUser.getId(), RECENT_SCORE_COUNT);

        if (leaderboardData == null) {
            leaderboardData = new LeaderboardService();
        }
        records = leaderboardData.getRecords(currentUser.getId());
        registerShutdownHookOnce();
    }

    public static void logout() {
        saveScoresOnExit();
        currentUser = null;
        records = null;
        newScores = null;
        recentScores = null;
    }

    private static void registerShutdownHookOnce() {
        synchronized (SHUTDOWN_HOOK_LOCK) {
            if (!shutdownHookRegistered) {
                Runtime.getRuntime().addShutdownHook(new Thread(UserService::saveScoresOnExit));
                shutdownHookRegistered = true;
            }
        }
    }

    private static synchronized void saveScoresOnExit() {
        if (newScores != null && currentUser != null && !newScores.isEmpty()) {
            ScoreUtil.saveScore(currentUser.getId(), currentUser.getName(), newScores);
            newScores.clear();
        }
    }

    public static boolean quickSave(Topic topic, int scorePoint) {
        ensureLoggedIn();
        Score score = new Score(topic, scorePoint, currentUser.getId(), currentUser.getName());
        newScores.add(score);

        for (int i = recentScores.length - 1; i > 0; i--) {
            recentScores[i] = recentScores[i - 1];
        }
        if (recentScores.length > 0) {
            recentScores[0] = score;
        }

        if (scorePoint > records[topic.ordinal()]) {
            records[topic.ordinal()] = scorePoint;
            leaderboardData.updateLeaderboard(score);
            return true;
        }
        return false;
    }

    public static Score[] getRecentScores() {
        ensureLoggedIn();
        return recentScores.clone();
    }

    public static TreeMap<Integer, List<Score>> getLeaderboard(Topic topic) {
        ensureLoggedIn();
        return leaderboardData.getTopicLeaderboard(topic);
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    private static void ensureLoggedIn() {
        if (currentUser == null || newScores == null || recentScores == null || records == null) {
            throw new IllegalStateException("No user is currently logged in.");
        }
    }
}
