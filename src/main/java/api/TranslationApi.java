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
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
public class TranslationApi {

    private static final String DICTIONARY_FILE = "data/dictionary.txt";
    private static final Map<String, String> TRANSLATION_CACHE = new HashMap<>();
    private static List<String> WORDS=null;
    public static String translate(String text) {
        if (TRANSLATION_CACHE.containsKey(text)) return TRANSLATION_CACHE.get(text);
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
                TRANSLATION_CACHE.put(text, decodeUnicode(result));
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
        if(WORDS!=null) return WORDS;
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
        WORDS=words;
        return words;
    }
    private static List<String> optionList(String correct, List<String> wrong, Random random) {
        List<String> opts = new ArrayList<>();
        opts.add(correct);
        opts.addAll(wrong);
        Collections.shuffle(opts, random);
        return opts;
    }
    public static TranslationQuestion getRandomQuestion() {
        List<String> allWords = loadWords();
        Random random = new Random();

        String englishWord;
        String correctAnswer;

        do {
            englishWord = allWords.get(random.nextInt(allWords.size()));
            correctAnswer = translate(englishWord);
        } while (correctAnswer.startsWith("Ошибка"));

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
        List<String> shuffled = optionList(correctAnswer, wrongOptions, random);
        for (int i = 0; i < 4; i++) options[i] = shuffled.get(i);

        return new TranslationQuestion(englishWord, correctAnswer, options);
    }
}