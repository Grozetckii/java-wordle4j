package ru.yandex.practicum;

import ru.yandex.practicum.exception.IllegalInputWordException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;
import ru.yandex.practicum.exception.WordleProgramException;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {
    static final String DEFAULT_DICTIONARY_FILE = "words_ru.txt";
    static final String DEFAULT_LOG_FILE = "wordle.log";

    public static void main(String[] args) {
        String dictFilePath = args.length > 0 ? args[0] : DEFAULT_DICTIONARY_FILE;
        String logFilePath  = args.length > 1 ? args[1] : DEFAULT_LOG_FILE;

        try (PrintWriter log = new PrintWriter(logFilePath, StandardCharsets.UTF_8)) {
            try {
                runGame(dictFilePath, log);
            } catch (WordleProgramException e) {
                log.println("Ошибка программы: " + e.getMessage());
                e.printStackTrace(log);
            } catch (RuntimeException e) {
                log.println("Ошибка времени исполнения: " + e.getMessage());
                e.printStackTrace(log);
            } catch (Exception e) {
                log.println("Непредвиденная ошибка: " + e.getMessage());
                e.printStackTrace(log);
            }
        } catch (IOException e) {
            System.err.println("Не удалось создать лог-файл: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void runGame(String dictFilePath, PrintWriter log) throws WordleProgramException {
        log.println("=== Запуск Wordle ===");

        WordleDictionary dictionary;
        try {
            dictionary = WordleDictionaryLoader.loadDictionary(dictFilePath, log);
        } catch (IOException e) {
            throw new WordleProgramException(
                    "Не удалось загрузить словарь из " + dictFilePath, e);
        }

        WordleGame game;
        try {
            game = WordleGame.create(dictionary, log);
        } catch (RuntimeException e) {
            throw new WordleProgramException("Не удалось создать игру: " + e.getMessage(), e);
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            gameLoop(game, scanner, log);
        }
    }

    private static void gameLoop(WordleGame game, Scanner scanner, PrintWriter log) {
        while (!game.isEndOfGame()) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                log.println("Ввод завершён (EOF), выход из игрового цикла");
                break;
            }
            String guess = scanner.nextLine();
            if (guess.isBlank()) {
                guess = game.getHint();
                System.out.println("> " + guess);
            }
            String pattern;
             try {
                 pattern = game.makeStep(guess);
                 System.out.println("> " + pattern);
             } catch (IllegalInputWordException | WordNotFoundInDictionaryException e) {
                 System.out.println("! " + e.getMessage() + ". Попробуйте снова.");
                 log.println("Отклонённый ввод \"" + guess + "\": " + e.getMessage());
             }
        }
        printResult(game);
    }

    private static void printResult(WordleGame game) {
        System.out.println();
        if (game.isWin()) {
            System.out.println("Поздравляем! Вы угадали слово: " + game.getAnswer());
        } else {
            System.out.println("Попытки закончились.");
            System.out.println("Загаданное слово было: " + game.getAnswer());
        }
    }
}
