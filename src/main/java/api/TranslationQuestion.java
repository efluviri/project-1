package main.java.api;

public class TranslationQuestion {
    public String englishWord;
    public String correctAnswer;
    public String[] options;

    public TranslationQuestion(String englishWord, String correctAnswer, String[] options) {
        this.englishWord = englishWord;
        this.correctAnswer = correctAnswer;
        this.options = options;
    }
}