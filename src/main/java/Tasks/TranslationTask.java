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
        int score = 0;
        int total = 5;

        for (int i = 0; i < total; i++) {
            TranslationQuestion q = TranslationApi.getRandomQuestion();
            currentQuestion = q;
            q.options = new String[]{q.options[0], q.options[1], q.options[2], q.options[3], "Выход из задания"};
            io.print("\n Слово " + (i + 1) + ": " + q.englishWord);
            io.printWithInlineButtons("Варианты: " ,q.options,new String[]{"/translation_opt1","/translation_opt2","/translation_opt3","/translation_opt4","/exit"});
            io.sendBuffer();
            String userInput = io.readline();
            if ("/exit".equals(userInput)||"exit".equals((userInput))){
                CoreUtils.printMainMenu(io);
                return ;
            }

            if(checkAnswer(io, chatId, userInput)) score++;
        }
        CoreUtils.printResult(score,total,io);
        io.sendBuffer();
        CoreUtils.printMainMenu(io);
    }

    public boolean checkAnswer(InOut io, long chatId, String userInput) {
        if (userInput == null) return false;
        String in = userInput.trim().toLowerCase();
        if ("/exit".equals(in)||"exit".equals((in))) return true;
        if(in.startsWith("/translation_opt")){
            int n=0;
            try{
                n=Integer.parseInt(in.substring(16));
            }catch(NumberFormatException ignored){}
            if(currentQuestion!=null &&n>=1&&n<=currentQuestion.options.length){
                in=currentQuestion.options[n-1].toLowerCase();
            }
        }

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