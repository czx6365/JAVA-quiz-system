package xjtlu.cpt111.assignment.quiz;

import xjtlu.cpt111.assignment.quiz.controller.*;

import java.util.HashMap;
import java.util.Map;

/** Application entry point and controller router. */
public class Main {
    private static Controller controller;
    private static final Map<String, Controller> CONTROLLERS = new HashMap<>();

    public static void main(String[] args) {
        controller = CONTROLLERS.computeIfAbsent("Auth", Main::getControllerInstance);
        while (true) {
            controller.start();
            String request = controller.getNextControllerRequest();
            if (request == null || request.isBlank()) {
                throw new IllegalStateException("Controller returned without a navigation request: "
                        + controller.getClass().getSimpleName());
            }
            controller = CONTROLLERS.computeIfAbsent(request, Main::getControllerInstance);
        }
    }

    private static Controller getControllerInstance(String controllerName) {
        return switch (controllerName) {
            case "Menu" -> new MenuController();
            case "Auth" -> new AuthController();
            case "Quiz" -> new QuizController();
            case "Leaderboard" -> new LeaderboardController();
            case "Dashboard" -> new DashboardController();
            default -> throw new IllegalArgumentException("Invalid controller name: " + controllerName);
        };
    }
}
