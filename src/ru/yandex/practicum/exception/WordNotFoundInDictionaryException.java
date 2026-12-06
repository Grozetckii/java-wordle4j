package ru.yandex.practicum.exception;

import java.io.Serial;

public class WordNotFoundInDictionaryException extends IllegalStateException {
    @Serial
    private static final long serialVersionUID = -991449639070285530L;

    public WordNotFoundInDictionaryException(String message) {
        super(message);
    }
}
