package ru.yandex.practicum.exception;

import java.io.Serial;

public class IllegalInputWordException extends IllegalArgumentException {
    @Serial
    private static final long serialVersionUID = 266549439336067328L;

    public IllegalInputWordException(String message) {
        super(message);
    }
}
