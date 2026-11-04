package ru.yandex.practicum;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WordleDictionaryLoaderTest {

    @Test
    @DisplayName("Выкинуть исключение, если имя файла пустое")
    void shouldThrowIllegalArgumentException_whenFilePathIsNullOrBlank() {
        var exception1 = assertThrows(IllegalArgumentException.class,
                () -> WordleDictionaryLoader.loadDictionary(null));
        var exception2 = assertThrows(IllegalArgumentException.class,
                () -> WordleDictionaryLoader.loadDictionary("  "));

        assertEquals("filePath is empty", exception1.getMessage());
        assertEquals("filePath is empty", exception2.getMessage());
    }

    @Test
    @DisplayName("Выкинуть исключение, если файл не найден")
    void shouldThrowIOException_whenFileDoesNotExists(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("no-such-file.txt");
        assertThrows(IOException.class, () -> WordleDictionaryLoader.loadDictionary(missing.toString()));
    }

    @Test
    @DisplayName("Загрузить словарь, если файл существует по переданному пути")
    void shouldLoadDictionary_whenFileExistsAtGivenPath() throws IOException {
        String path = getResourcePath("words_ru_test.txt");
        WordleDictionary dictionary = WordleDictionaryLoader.loadDictionary(path);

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
