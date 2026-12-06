package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class WordleDictionaryLoader {

    /**
     * Загрузить словарь и вернуть объект {@link WordleDictionary}
     *
     * @param filePath путь к файлу со списком слов для игры
     * @param log логгер
     * @return Объект словаря
     * @throws IllegalArgumentException если путь к файлу {@code filePath} или логгер {@code log} пустые
     * @throws IOException если указанный файл не существует, является каталогом, а не обычным файлом, или по какой-либо другой причине не может быть открыт для чтения
     * */
    public static WordleDictionary loadDictionary(String filePath, PrintWriter log) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("filePath is empty");
        }
        if (log == null) {
            throw new IllegalArgumentException("log is null");
        }

        WordleDictionary dictionary = new WordleDictionary();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                dictionary.addWord(line.strip());
            }
        }

        log.println("Словарь загружен: %s, слов: %d".formatted(filePath, dictionary.getWords().size()));
        return dictionary;
    }
}