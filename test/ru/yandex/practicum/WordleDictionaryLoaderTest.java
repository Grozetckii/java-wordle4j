package ru.yandex.practicum;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WordleDictionaryLoaderTest {

    PrintWriter log = new PrintWriter(System.out, true, StandardCharsets.UTF_8);

    @Test
    @DisplayName("Выкинуть исключение, если имя файла пустое")
    void shouldThrowIllegalArgumentException_whenFilePathIsNullOrBlank() {
        var exception1 = assertThrows(IllegalArgumentException.class,
                () -> WordleDictionaryLoader.loadDictionary(null, log));
        var exception2 = assertThrows(IllegalArgumentException.class,
                () -> WordleDictionaryLoader.loadDictionary("  ", log));

        assertEquals("filePath is empty", exception1.getMessage());
        assertEquals("filePath is empty", exception2.getMessage());
    }

    @Test
    @DisplayName("Выкинуть исключение, если файл не найден")
    void shouldThrowIOException_whenFileDoesNotExists(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("no-such-file.txt");
        assertThrows(IOException.class, () -> WordleDictionaryLoader.loadDictionary(missing.toString(), log));
    }

    @Test
    @DisplayName("Загрузить словарь, если файл существует по переданному пути")
    void shouldLoadDictionary_whenFileExistsAtGivenPath() throws IOException {
        String path = getResourcePath("words_ru_test.txt");
        WordleDictionary dictionary = WordleDictionaryLoader.loadDictionary(path, log);

        assertEquals("слово", dictionary.getWords().getFirst());
        assertEquals("камыш", dictionary.getWords().get(1));
        assertEquals("абзац", dictionary.getWords().get(2));
    }

    private String getResourcePath(String name) {
        Path path = Path.of("test", "resources", name);

        if (!path.toFile().exists()) {
            throw new IllegalArgumentException(name + " не найден, проверьте путь: " + path.toAbsolutePath());
        }

        return path.toString();
    }
}
