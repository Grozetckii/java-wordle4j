package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {
    public static final int WORD_LENGTH = 5;
    private static final Pattern RUSSIAN_WORD = Pattern.compile("[а-я]{" + WORD_LENGTH + "}");

    private final List<String> words;

    /**
     * Проверить слово на валидность.
     *
     * @param word Проверяемое слово
     * @return Возвращает {@code true}, если слово состоит из 5 русских букв, иначе false
     * */
    public static boolean isWordValid(String word) {
        if (word == null) {
            return false;
        }
        return RUSSIAN_WORD.matcher(normalizeWord(word)).matches();
    }

     /**
      * Нормализовать слово.
      * Заменяет букву 'ё' на 'е', приводит слово к нижниму регистру.
      *
      * @param word Входящее слово
      * @return Нормализованное слово.
      * */
    public static String normalizeWord(String word) {
        if (word == null) {
            return null;
        }
        return word.strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    public WordleDictionary() {
        this.words = new ArrayList<>();
    }

    /**
     * Получить список слов из словаря.
     * Возвращает копию внутреннего списка слов.
     *
     * @return Копия внутреннего списка слов
     * */
    public List<String> getWords() {
        return List.copyOf(words);
    }

    /**
     * Добавить слово в словарь.
     * Нормализует и валидирует входящее слово, если валидно, то добавляет в словарь.
     *
     * @param word Входящее слово
     * */
    public void addWord(String word) {
        if (isWordValid(word)) {
            words.add(normalizeWord(word));
        }
    }

    /**
     * Получить рандомное слово из словаря.
     *
     * @return Рандомное слово из словаря
     * @throws IllegalStateException если словарь пуст
     * */
    public String chooseRandomWord() {
        if (words.isEmpty()) {
            throw new IllegalStateException("word list is empty");
        }
        return words.get(ThreadLocalRandom.current().nextInt(words.size()));
    }

    /**
     * Проверить вхождение слова в словарь.
     * Перед проверкой нормализует входящее слово.
     *
     * @param word Входящее слово
     * @return Признак вхождения слова в словарь
     * */
    public boolean contains(String word) {
        return words.contains(normalizeWord(word));
    }
}