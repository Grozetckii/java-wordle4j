package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {

    private static final int WORD_LENGTH = 5;
    private static final Pattern RUSSIAN_WORD = Pattern.compile("[а-яА-Я]{" + WORD_LENGTH + "}");

    private final List<String> words;

    public WordleDictionary() {
        words = new ArrayList<>();
    }

    public List<String> getWords() {
        return words;
    }

    public void addWord(String word) {
        String normalized = normalizeWord(word);
        if (isWordValid(normalized)) {
            words.add(normalized);
        }
    }

    private boolean isWordValid(String word) {
        return word != null && RUSSIAN_WORD.matcher(word).matches();
    }

    private String normalizeWord(String word) {
        if (word == null) {
            return null;
        }
        return word
                .strip()
                .toLowerCase(Locale.ROOT)
                .replace('ё', 'е');
    }
}
