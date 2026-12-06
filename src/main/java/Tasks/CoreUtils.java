package main.java.Tasks;
import main.java.inout.*;
import main.java.inout.InOut;
import main.java.db.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.sql.*;

public class CoreUtils {

    public static void printResult(int score, int total, InOut io) {
        double percentage = ((double) score / total) * 100;
        io.print("ТЕСТ ЗАВЕРШЕН");
        io.print("Правильных ответов: " + score + "/" + total);
        if (percentage == 100.0) {
            io.print("Идеально!");
        } else if (percentage > 70.0) {
            io.print("Хорошо!");
        } else {
            io.print("Нужно повторить.");
        }
        io.sendBuffer();
    }

    public static void processTasks(InOut io, long userId, Map<String, String> tasksMap, String taskType, String mapName) {
        int score = 0;
        int total = tasksMap.size();

        for (Map.Entry<String, String> entry : tasksMap.entrySet()) {
            String taskSentence = entry.getKey();
            String correctAnswer = entry.getValue();
            io.printWithInlineButtons(
                    taskSentence,
                    new String[]{"ВЫХОД ИЗ ЗАДАНИЯ"},
                    new String[]{"/exit"}
            );

            String userInput = io.readline().toLowerCase();

            if ("/exit".equals(userInput)) { return; }

            boolean isCorrect = userInput.equalsIgnoreCase(correctAnswer);
            if (isCorrect) {
                io.print("Верно! \n");
                score++;
            } else {
                io.print(String.format("Ошибка. Правильный ответ: %s%n", correctAnswer));
            }
            int questionHash = Math.abs(taskSentence.hashCode());
            String key = Long.toHexString(questionHash).substring(0, 4);
            String uniqueTaskId;
            if (!mapName.isEmpty()) {
                uniqueTaskId = taskType + "_" + mapName + "_" + key;
            } else {
                uniqueTaskId = taskType + "_" + key;
            }
            DbStats.logAnswer(userId, uniqueTaskId, isCorrect, io);
        }
        printResult(score, total, io);
    }
    public static void printMainMenu(InOut io) {
        io.printWithInlineButtons(
                "Выбери задание:",
                new String[]{"Заполнить пропуск", "Уроки по темам", "Переведи слово", "Игра: Угадай слово", "Статистика", "Прогресс"},
                new String[]{"/fillblank", "/rules", "/vocabulary", "/guess", "/stats", "/progress"}
        );
    }

}