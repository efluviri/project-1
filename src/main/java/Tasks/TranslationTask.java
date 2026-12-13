package main.java.Tasks;

import main.java.api.TranslationApi;
import main.java.api.TranslationQuestion;
import main.java.db.DbStats;
import main.java.inout.InOut;

public class TranslationTask implements Task {
    private TranslationQuestion currentQuestion;

    @Override
    public void start(InOut io, long chatId) {
        io.print("ПЕРЕВОД СЛОВА");
        io.sendBuffer();
        for (int i = 0; i < 6; i++) {
            TranslationQuestion q = TranslationApi.getRandomQuestion();
            currentQuestion = q;
            io.print("\n Слово " + (i + 1) + ": " + q.englishWord);
            io.print("Варианты: " + String.join(" ", q.options));
            String userInput = io.readline();
            checkAnswer(io, chatId, userInput);
        }
        io.sendBuffer();
        CoreUtils.printMainMenu(io);
    }

    public boolean checkAnswer(InOut io, long chatId, String userInput) {
        if (userInput == null) return false;
        String in = userInput.trim().toLowerCase();
        if ("exit".equals(in)) return true;
        if (currentQuestion.correctAnswer.equalsIgnoreCase(in)) {
            io.print("Верно! ");
            DbStats.logAnswer(chatId, "translation", true, io);
            return true;
        } else {
            io.print("Ошибка. Правильный ответ: " + currentQuestion.correctAnswer);
            DbStats.logAnswer(chatId, "translation", false, io);
            return false;
        }
    }
}