package xjtlu.cpt111.assignment.quiz.my_util;

import xjtlu.cpt111.assignment.quiz.model.Question;
import xjtlu.cpt111.assignment.quiz.my_model.Topic;
import xjtlu.cpt111.assignment.quiz.util.IOUtilities;

/** Utilities for loading topic-specific question banks. */
public final class QuestionUtil {
    private QuestionUtil() {}

    public static Question[] loadQuestions(Topic topic) {
        String fileName = "questions_" + topic.getFileNamePart() + ".xml";
        return IOUtilities.readQuestions(ResourcePaths.questionsBank().resolve(fileName).toString());
    }
}
