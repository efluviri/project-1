package main.java.api;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TranslationApi {

    private static final String DICTIONARY_FILE = "data/dictionary.txt";

    public static String translate(String text) {
        try {
            String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8);
            String urlStr = "https://api.mymemory.translated.net/get?q=" + encodedText + "&langpair=en|ru";
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            conn.disconnect();

            String json = response.toString();
            int start = json.indexOf("\"translatedText\":\"") + 18;
            int end = json.indexOf("\"", start);

            if (start > 17 && end > start) {
                String result = json.substring(start, end);
                return decodeUnicode(result);
            } else {
                return "Ошибка перевода";
            }
        } catch (Exception e) {
            return "Ошибка API";
        }
    }

    private static String decodeUnicode(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '\\' && i + 5 < str.length() && str.charAt(i + 1) == 'u') {
                String hex = str.substring(i + 2, i + 6);
                try {
                    sb.append((char) Integer.parseInt(hex, 16));
                    i += 5;
                } catch (NumberFormatException e) {
                    sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static List<String> loadWords() {
        List<String> words = new ArrayList<>();
        try {
            words = Files.readAllLines(Paths.get(DICTIONARY_FILE));
            words.removeIf(String::isEmpty);
        } catch (Exception e) {
            System.err.println("Не удалось прочитать словарь: " + e.getMessage());
            words.add("apple");
            words.add("dog");
            words.add("cat");
        }
        return words;
    }

    public static TranslationQuestion getRandomQuestion() {
        List<String> allWords = loadWords();
        Random random = new Random();

        String englishWord;
        String correctAnswer;

        do {
            englishWord = allWords.get(random.nextInt(allWords.size()));
            correctAnswer = translate(englishWord);
        } while (correctAnswer.startsWith("Ошибка") || correctAnswer.equals(englishWord));

        List<String> wrongOptions = new ArrayList<>();
        while (wrongOptions.size() < 3) {
            String otherWord = allWords.get(random.nextInt(allWords.size()));
            if (otherWord.equals(englishWord)) continue;

            String otherTranslation = translate(otherWord);

            if (!otherTranslation.startsWith("Ошибка") &&
                    !otherTranslation.equals(otherWord) &&
                    !otherTranslation.equals(correctAnswer) &&
                    !wrongOptions.contains(otherTranslation)) {
                wrongOptions.add(otherTranslation);
            }
        }
        String[] options = new String[4];
        options[0] = correctAnswer;
        for (int i = 0; i < 3; i++) {
            options[i + 1] = wrongOptions.get(i);
        }

        for (int i = options.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            String temp = options[i];
            options[i] = options[j];
            options[j] = temp;
        }

        return new TranslationQuestion(englishWord, correctAnswer, options);
    }

    public static void main(String[] args) {
        System.out.println("Тест игры:");
        for (int i = 0; i < 3; i++) {
            TranslationQuestion q = getRandomQuestion();
            System.out.println("Слово: " + q.englishWord);
            System.out.print("Варианты: ");
            for (String opt : q.options) {
                System.out.print("[" + opt + "] ");
            }
            System.out.println("\nПравильный: " + q.correctAnswer + "\n");
        }
    }
}