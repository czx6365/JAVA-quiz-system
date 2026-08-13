package xjtlu.cpt111.assignment.quiz.controller;

import xjtlu.cpt111.assignment.quiz.model.Question;
import xjtlu.cpt111.assignment.quiz.my_model.Topic;
import xjtlu.cpt111.assignment.quiz.my_util.QuestionUtil;
import xjtlu.cpt111.assignment.quiz.service.QuestionService;
import xjtlu.cpt111.assignment.quiz.service.UserService;
import xjtlu.cpt111.assignment.quiz.view.QuizView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Controller for topic selection, question sampling, scoring, and persistence. */
public class QuizController implements Controller {
    private final QuizView view;
    private String nextController;

    public QuizController() {
        view = new QuizView(this);
    }

    @Override
    public void start() {
        view.display();
    }

    @Override
    public String getNextControllerRequest() {
        return nextController;
    }

    public void startQuiz(Topic topic) {
        if (topic == null) {
            nextController = "Menu";
            return;
        }

        List<Question> validQuestions = new ArrayList<>();
        for (Question question : QuestionUtil.loadQuestions(topic)) {
            if (QuestionService.isValidQuestion(question)) {
                validQuestions.add(question);
            }
        }
        Collections.shuffle(validQuestions);

        Question[] selectedQuestions = new Question[4];
        for (Question question : validQuestions) {
            switch (question.getDifficulty()) {
                case EASY -> setIfEmpty(selectedQuestions, 0, question);
                case MEDIUM -> setIfEmpty(selectedQuestions, 1, question);
                case HARD -> setIfEmpty(selectedQuestions, 2, question);
                case VERY_HARD -> setIfEmpty(selectedQuestions, 3, question);
            }
        }

        for (Question question : selectedQuestions) {
            if (question == null) {
                System.out.println("This topic does not contain a valid question for every difficulty level.");
                nextController = "Menu";
                return;
            }
        }

        view.startQuiz();
        int scorePoint = 0;
        for (int i = 0; i < selectedQuestions.length; i++) {
            Question question = selectedQuestions[i];
            int answer = view.getAnswer(
                    question.toString("Question #" + (i + 1), false),
                    question.getOptions().length
            );
            if (answer == QuestionService.getCorrectAnswer(question)) {
                scorePoint += 10 * (i + 1);
            }
        }

        boolean breakRecord = UserService.quickSave(topic, scorePoint);
        view.displayResult(scorePoint, breakRecord);
        nextController = "Menu";
    }

    private static void setIfEmpty(Question[] selectedQuestions, int index, Question question) {
        if (selectedQuestions[index] == null) {
            selectedQuestions[index] = question;
        }
    }

    public void backToMenu() {
        nextController = "Menu";
    }
}
