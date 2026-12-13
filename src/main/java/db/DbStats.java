package main.java.db;

import main.java.inout.InOut;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DbStats {

    public static synchronized List<Long> getInactiveUsers(int hours) {
        List<Long> result = new ArrayList<>();
        String sql = "SELECT DISTINCT user_id FROM user_answers WHERE user_id <> 'test_user' AND timestamp < datetime('now', ? || ' minutes')";
        //String sql = "SELECT DISTINCT user_id FROM user_answers WHERE user_id <> 'test_user' AND timestamp < datetime('now', ? || ' hours')";
        try (
                PreparedStatement ps = DbPlan.conn.prepareStatement(sql)) {
            ps.setInt(1, hours * -1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    result.add(Long.parseLong(rs.getString("user_id")));
            }
        } catch (Exception e) {System.err.println("Таймер: " + e.getMessage()); }
        return result;
    }

    public static synchronized void logAnswer(long userId, String taskId, boolean isCorrect, InOut io) {
        try (
                PreparedStatement pstmt = DbPlan.conn.prepareStatement(
                        "INSERT INTO user_answers(user_id, task_id, is_correct) VALUES(?, ?, ?)"
                )
        ) {
            pstmt.setString(1, Long.toString(userId));
            pstmt.setString(2, taskId);
            pstmt.setBoolean(3, isCorrect);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            io.print(" Ошибка записи статистики: " + e.getMessage());
        }
    }

    public static synchronized void printAllTimeStats(long userId, InOut io) {
        System.out.println("DEBUG: Вызван printAllTimeStats для " + userId);
        String sqlCount = """ 
                SELECT COUNT(*) AS total,
                 SUM(is_correct) AS correct
                FROM user_answers WHERE user_id=?
                """;
        try (
                PreparedStatement pstmt = DbPlan.conn.prepareStatement(sqlCount)
        ) {
            pstmt.setString(1, Long.toString(userId));
            ResultSet rs = pstmt.executeQuery();
            if (!rs.next()) {
                io.print("\nУ тебя пока нет результатов.");
                return;
            }
            int total = rs.getInt("total");
            int correct = rs.getInt("correct");
            if (total == 0) {
                io.print("\nТы ещё не ответил ни на один вопрос!");
            } else {
                double accuracy = (double) correct / total;
                io.print("\n ТВОЯ СТАТИСТИКА С НАЧАЛА ОБУЧЕНИЯ ");
                io.print("\nТы решил " + String.format("%.2f%%", accuracy * 100) + "\n");
                io.print("Правильные ответы: " + correct + " из " + total + "\n");
            }
        } catch (SQLException e) {
            io.print(" Ошибка получения статистики: " + e.getMessage());
        }
    }

    public static synchronized void printProgress(long userId, InOut io) {
        String sql = """ 
                SELECT
                     CASE
                       WHEN INSTR(task_id, '_') > 0
                       THEN SUBSTR(task_id, 1, INSTR(task_id, '_') - 1)
                       ELSE task_id
                     END AS topic_group,
                     COUNT(*) AS total_attempts,
                     SUM(is_correct) AS correct_answers
                FROM user_answers
                WHERE user_id = ?
                GROUP BY topic_group
                ORDER BY topic_group ASC;
                """;
        try (
                PreparedStatement pstmt = DbPlan.conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, Long.toString(userId));
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                io.print("\nУ тебя пока нет результатов.");
                return;
            }
            io.print("\n ТВОЙ ПРОГРЕСС ПО ЗАДАНИЯМ ");
            do {
                String topic = rs.getString("topic_group");
                int total = rs.getInt("total_attempts");
                int correct = rs.getInt("correct_answers");
                double accuracy = (double) correct / total;
                io.print(String.format("%-20s | %.2f%%%n", topic, accuracy * 100));
            } while (rs.next());
        } catch (SQLException e) {
            io.print(" Не удалось получить статистику: " + e.getMessage());
        }
    }

}
