package main.java.db;
import main.java.inout.*;
import java.sql.*;

public class DbPlan {
    public static String DB_PATH = System.getProperty("bot.db", "data/statistics.db");
    public static Connection conn = null;

    public static void initDatabase(InOut io) throws SQLException {
        conn = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
        try (
                Statement stmt = conn.createStatement()
        ) {
            String sql = """ 
                    CREATE TABLE IF NOT EXISTS user_answers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id TEXT NOT NULL,
                    task_id TEXT NOT NULL,
                    is_correct BOOLEAN NOT NULL,
                    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
                    );
                    """;

            stmt.execute(sql);
            io.print(" Структура базы данных создана.");
        } catch (SQLException e) {
            io.print(" Не удалось создать таблицу базы данных: " + e.getMessage());
        }
    }
}
