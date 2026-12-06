package ru.yandex.practicum.exception;

import java.io.Serial;

public class WordleProgramException extends Exception {
    @Serial
    private static final long serialVersionUID = -7999774134304577765L;

    public WordleProgramException(String message, Throwable cause) {
        super(message, cause);
    }
}