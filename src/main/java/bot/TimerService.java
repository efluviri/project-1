package main.java.bot;

import main.java.db.DbStats;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TimerService {
    private final TelegramClient telegramClient;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private static final Duration CHECK_INTERVAL = Duration.ofHours(12);

    public TimerService(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::checkInactiveUsers, 0, 1, TimeUnit.MINUTES);
        //scheduler.scheduleAtFixedRate(this::checkInactiveUsers, 0, CHECK_INTERVAL.toHours(), TimeUnit.HOURS);
        System.out.println("TimerService запущен (проверка раз в"+(int)CHECK_INTERVAL.toHours()+ "часов)");

    }
    private void checkInactiveUsers() {
        System.out.println("[TIMER] Проверка неактивных...");
        List<Long> inactiveUsers = DbStats.getInactiveUsers(1);
        //List<Long> inactiveUsers = DbStats.getInactiveUsers((int)CHECK_INTERVAL.toHours());

        if (inactiveUsers.isEmpty()) {
            System.out.println("[TIMER] Все активны");
            return;
        }
        for (Long chatId : inactiveUsers) {
            try {
                SendMessage msg = new SendMessage(String.valueOf(chatId), "Напоминание: вы не проходили задания 12 часов. Вернитесь!");
                telegramClient.execute(msg);
                System.out.println("[TIMER] Отправлено: " + chatId);
            } catch (TelegramApiException e) {
                System.err.println("[TIMER] Ошибка " + chatId + ": " + e.getMessage());
            }
        }
    }

}