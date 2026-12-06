package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {

    private PrintWriter log;
    private StringWriter logBuffer;

    @BeforeEach
    void setUp() {
        logBuffer = new StringWriter();
        log = new PrintWriter(logBuffer, true);
    }

    @Test
    void game_winOnFifthTry() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово", "пирог", "кошка");

        game.makeStep("ежики");
        game.makeStep("слово");
        game.makeStep("пирог");
        game.makeStep("кошка");

        assertFalse(game.isEndOfGame(), "после 4 ходов игра не должна закончиться");
        assertFalse(game.isWin());

        String pattern = game.makeStep("абвгд");

        assertEquals("+++++", pattern);
        assertTrue(game.isWin());
        assertTrue(game.isEndOfGame());
    }

    @Test
    void game_winUsingOnlyHints() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики");

        String h1 = game.getHint();
        assertEquals("ежики", h1);
        game.makeStep(h1);

        assertFalse(game.isWin());

        String h2 = game.getHint();
        assertEquals("абвгд", h2, "при пустом пуле getHint возвращает answer");
        game.makeStep(h2);

        assertTrue(game.isWin());
        assertTrue(game.isEndOfGame());
    }

    @Test
    void game_loseAfterSixWrongGuesses() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики");

        for (int i = 0; i < 6; i++) {
            String pattern = game.makeStep("ежики");
            assertNotEquals("+++++", pattern, "не должно быть победы");
        }

        assertTrue(game.isEndOfGame());
        assertFalse(game.isWin());
        assertEquals(6, logText().lines().filter(l -> l.contains("ежики ->")).count());
    }

    private String logText() {
        log.flush();
        return logBuffer.toString();
    }

    private WordleGame gameWith(String answer, String... words) {
        WordleDictionary dict = new WordleDictionary();
        for (String w : words) dict.addWord(w);
        return new WordleGame(dict, log, answer);
    }
}
