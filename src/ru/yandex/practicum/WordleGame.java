package ru.yandex.practicum;

import ru.yandex.practicum.exception.IllegalInputWordException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {
    private static final int MAX_STEPS = 6;
    private static final int WORD_LENGTH = WordleDictionary.WORD_LENGTH;

    private final String answer;
    private final Map<Character, List<Integer>> letterIdsInAnswer = new HashMap<>();
    private final Set<String> previousGuesses = new HashSet<>();
    private final Set<String> previousHints = new HashSet<>();
    private final WordleDictionary dictionary;
    private final PrintWriter log;

    private int steps;
    private boolean win;
    private List<String> candidates;

    /**
     * Создать игру.
     *
     * @param dictionary словарь, который содержит список слов для игры
     * @param log логгер
     * */
    public static WordleGame create(WordleDictionary dictionary, PrintWriter log) {
        if (dictionary == null || dictionary.getWords() == null || dictionary.getWords().isEmpty()) {
            throw new IllegalArgumentException("dictionary is null or empty");
        }
        if (log == null) {
            throw new IllegalArgumentException("log is null");
        }
        return new WordleGame(dictionary, log, dictionary.chooseRandomWord());
    }

    /**
     * Создать игру, делегируя загадывание слова.
     *
     * @param dictionary словарь, который содержит список слов для игры
     * @param log логгер
     * @param answer загаданное слово
     * @throws IllegalArgumentException если словарь {@code dictionary} или логгер {@code log} пустые
     */
    WordleGame(WordleDictionary dictionary, PrintWriter log, String answer) {
        if (dictionary == null || dictionary.getWords() == null || dictionary.getWords().isEmpty()) {
            throw new IllegalArgumentException("dictionary is null or empty");
        }
        if (log == null) {
            throw new IllegalArgumentException("log is null");
        }

        this.dictionary = dictionary;
        this.answer = answer;
        this.log = log;
        this.candidates = dictionary.getWords().stream()
                .filter(w -> !w.equals(answer))
                .collect(Collectors.toList());
        fillIndexMap(answer, letterIdsInAnswer);
        log.println("Игра создана, загаданное слово: " + answer);
    }

    private static void fillIndexMap(String word, Map<Character, List<Integer>> letterIdxInAnswer) {
        for (int i = 0; i < word.length(); i++) {
            letterIdxInAnswer.computeIfAbsent(word.charAt(i), k -> new ArrayList<>()).add(i);
        }
    }

    public String getAnswer() {
        return answer;
    }

    /**
     * Получить признак победы.
     *
     * @return Флаг {@code true}, если игра выиграна, иначе {@code false}
     * */
    public boolean isWin() {
        return win;
    }

    /**
     * Получить признак законченности игры.
     *
     * @return Флаг {@code true}, если игра закончена, иначе {@code false}
     * */
    public boolean isEndOfGame() {
        return win || steps >= MAX_STEPS;
    }

    /**
     * Получить подсказку.
     * Метод рандомно выбирает кандидата на подсказку из списка кандидатов {@link candidates}.
     * Если список кандидатов пуст, возвращает ответ {@link answer}
     *
     * @return Подсказка
     * */
    public String getHint() {
        if (isEndOfGame()) {
            throw new IllegalStateException("Игра уже завершена");
        }

        List<String> pool = candidates.stream()
                .filter(w -> !previousGuesses.contains(w))
                .filter(w -> !previousHints.contains(w))
                .filter(w -> !w.equals(answer))
                .toList();

        if (pool.isEmpty()) {
            log.println("Нет кандидатов для подсказки, отдаём ответ");
            return answer;
        }

        String hint = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        previousHints.add(hint);
        log.println("Выдана подсказка: " + hint);
        return hint;
    }

    /**
     * Зафиксировать предположение и вернуть паттерн Wordle.
     * Метод проверяет на корректность пользовательский ввод,
     * фиксирует сделанный ход и возвращает соответствующий паттерн сравнения Wordle.
     *
     * @param userInput пользовательский ввод
     * @return Паттерн Wordle, результат сравнения {@code userInput} c загаданным словом {@link answer}
     * @throws IllegalStateException если на момент вызова метода игра уже завершена
     * */
    public String makeStep(String userInput) {
        if (isEndOfGame()) {
            throw new IllegalStateException("Игра уже завершена");
        }
        String guess = verifyWord(userInput);
        String pattern;
        if (guess.equals(answer)) {
            win = true;
            pattern = "+++++";
        } else {
            pattern = compareWordle(guess);
        }

        previousGuesses.add(guess);
        candidates = candidates.stream()
                .filter(w -> matchesConstraints(w, guess, pattern))
                .collect(Collectors.toList());
        steps++;

        log.println("Ход №" + steps + ": " + guess + " -> " + pattern);
        return pattern;
    }

    private String verifyWord(String userInput) {
        String userWord = WordleDictionary.normalizeWord(userInput);
        if (!WordleDictionary.isWordValid(userWord)) {
            throw new IllegalInputWordException("Слово должно состоять из " + WORD_LENGTH + " русских букв");
        }
        if (!dictionary.contains(userWord)) {
            throw new WordNotFoundInDictionaryException("Слова \"%s\" нет в словаре".formatted(userWord));
        }
        return userWord;
    }

    private String compareWordle(String guess) {
        if (guess == null || guess.length() != WORD_LENGTH) {
            throw new IllegalArgumentException("words must be length " + WORD_LENGTH);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < answer.length(); i++) {
            List<Integer> charIds = letterIdsInAnswer.get(guess.charAt(i));
            if (charIds == null || charIds.isEmpty()) {
                sb.append("-");
            } else if (charIds.contains(i)) {
                sb.append("+");
            } else {
                sb.append("^");
            }
        }

        return sb.toString();
    }

    private static boolean matchesConstraints(String candidate, String guess, String pattern) {
        int len = guess.length();
        Map<Character, Integer> required = new HashMap<>();
        Set<Character> absent = new HashSet<>();
        for (int i = 0; i < len; i++) {
            char c = guess.charAt(i);
            char p = pattern.charAt(i);
            if (p == '+' || p == '^') {
                required.merge(c, 1, Integer::sum);
            } else if (p == '-') {
                absent.add(c);
            }
        }
        Map<Character, Integer> cnt = new HashMap<>();
        for (char c : candidate.toCharArray()) {
            cnt.merge(c, 1, Integer::sum);
        }

        for (char c : absent) {
            if (cnt.getOrDefault(c, 0) > 0) {
                return false;
            }
        }
        for (Map.Entry<Character, Integer> e : required.entrySet()) {
            if (cnt.getOrDefault(e.getKey(), 0) < e.getValue()) {
                return false;
            }
        }
        for (int i = 0; i < len; i++) {
            char p = pattern.charAt(i);
            char g = guess.charAt(i);
            char c = candidate.charAt(i);
            if (p == '+') {
                if (c != g) {
                    return false;
                }
            } else if (p == '^') {
                if (c == g) {
                    return false;
                }
            }
        }

        return true;
    }
}
