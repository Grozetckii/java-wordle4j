package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.IllegalInputWordException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WordleGameTest {
    private WordleDictionary dictionary;
    private PrintWriter log;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
        dictionary.addWord("абвгд");
        dictionary.addWord("ежики");
        dictionary.addWord("слово");
        dictionary.addWord("пирог");
        dictionary.addWord("кошка");

        log = new PrintWriter(new StringWriter(), true);
    }

    @Test
    void constructor_throwsOnNullDictionary() {
        assertThrows(IllegalArgumentException.class, () -> WordleGame.create(null, log));
    }

    @Test
    void constructor_throwsOnEmptyDictionary() {
        assertThrows(IllegalArgumentException.class, () -> WordleGame.create(new WordleDictionary(), log));
    }

    @Test
    void constructor_throwsOnNullLog() {
        assertThrows(IllegalArgumentException.class, () -> WordleGame.create(dictionary, null));
    }

    @Test
    void constructor_picksAnswerFromDictionary() {
        WordleGame game = WordleGame.create(dictionary, log);
        assertTrue(dictionary.getWords().contains(game.getAnswer()));
    }

    @Test
    void makeStep_throwsOnInvalidWord() {
        WordleGame game = WordleGame.create(dictionary, log);

        assertThrows(IllegalInputWordException.class, () -> game.makeStep("word"));
        assertThrows(IllegalInputWordException.class, () -> game.makeStep("слов"));
        assertThrows(IllegalInputWordException.class, () -> game.makeStep("сл0во"));
    }

    @Test
    void makeStep_throwsOnWordNotInDictionary() {
        WordleGame game = WordleGame.create(dictionary, log);
        assertThrows(WordNotFoundInDictionaryException.class, () -> game.makeStep("ааааа"));
    }

    @Test
    void makeStep_normalizesInput() {
        WordleGame game = WordleGame.create(dictionary, log);

        String pattern = game.makeStep("  ЁЖИКИ  ");

        assertNotNull(pattern);
        assertEquals(5, pattern.length());
    }

    @Test
    void makeStep_returnsAllPlusOnWin() {
        WordleGame game = WordleGame.create(dictionary, log);

        String pattern = game.makeStep(game.getAnswer());

        assertEquals("+++++", pattern);
        assertTrue(game.isWin());
    }

    @Test
    void makeStep_throwsWhenGameAlreadyFinished() {
        WordleGame game = WordleGame.create(dictionary, log);

        game.makeStep(game.getAnswer());

        assertThrows(IllegalStateException.class, () -> game.makeStep("ежики"));
    }

    @Test
    void makeStep_endsGameAfterMaxSteps() {
        WordleGame game = WordleGame.create(dictionary, log);
        String answer = game.getAnswer();
        String other = dictionary.getWords().stream()
                .filter(w -> !w.equals(answer))
                .findFirst()
                .orElseThrow();

        for (int i = 0; i < 6; i++) {
            game.makeStep(other);
        }

        assertTrue(game.isEndOfGame());
        assertFalse(game.isWin());
    }

    @Test
    void getHint_returnsWordFromDictionary() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово");

        String hint = game.getHint();

        assertTrue(List.of("абвгд", "ежики", "слово").contains(hint));
    }

    @Test
    void getHint_doesNotReturnAnswer() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово");
        assertNotEquals("абвгд", game.getHint());
    }

    @Test
    void getHint_doesNotRepeatPreviousHints() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово", "пирог");

        String h1 = game.getHint();
        String h2 = game.getHint();

        assertNotEquals(h1, h2);
    }

    @Test
    void getHint_doesNotReturnPreviousGuesses() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово");

        game.makeStep("ежики");

        assertNotEquals("ежики", game.getHint());
    }

    @Test
    void getHint_throwsWhenGameFinished() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики");

        game.makeStep("абвгд");

        assertThrows(IllegalStateException.class, game::getHint);
    }

    @Test
    void getHint_throwsWhenMaxStepsReached() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики");

        for (int i = 0; i < 6; i++) {
            game.makeStep("ежики");
        }

        assertThrows(IllegalStateException.class, game::getHint);
    }

    @Test
    void getHint_returnsAnswerWhenNoCandidatesAfterForbiddenLetters() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "пирог");

        game.makeStep("ежики");

        assertEquals("абвгд", game.getHint());
    }

    @Test
    void getHint_returnsCandidateWithoutForbiddenLetters() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово");

        game.makeStep("ежики");

        assertEquals("слово", game.getHint());
    }

    @Test
    void getHint_filtersOutWordsWithWrongPlusPositions() {
        WordleGame game = gameWith("абвгд", "абвгд", "абвге", "абвгж", "ежики");

        game.makeStep("абвге");

        assertEquals("абвгж", game.getHint());
    }

    @Test
    void getHint_rejectsCandidateWithWrongLetterAtPlusPosition() {
        WordleGame game = gameWith("абвгд", "абвгд", "абвге", "бавгж");

        game.makeStep("абвге");

        assertEquals("абвгд", game.getHint());
    }

    @Test
    void getHint_hintSatisfiesCaretConstraint() {
        WordleGame game = gameWith("абвгд", "абвгд", "бавгд");

        game.makeStep("бавгд");
        String hint = game.getHint();

        assertEquals("абвгд", hint);
    }

    @Test
    void getHint_rejectsCandidateWithLetterAtCaretPosition() {
        WordleGame game = gameWith("абвгд", "абвгд", "бавгд", "бадгв");

        game.makeStep("бавгд");

        assertEquals("абвгд", game.getHint());
    }

    @Test
    void getHint_returnsSingleCandidateAfterCombinedFilter() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово", "пирог");

        game.makeStep("ежики");

        assertEquals("слово", game.getHint());
    }

    @Test
    void getHint_emptyPoolAfterMultipleSteps() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово", "пирог");

        game.makeStep("ежики");
        game.makeStep("слово");

        assertEquals("абвгд", game.getHint());
    }

    @Test
    void getHint_allowsRepeatedAllowedLetters() {
        WordleGame game = gameWith("абвгд", "абвгд", "ежики", "слово");

        game.makeStep("ежики");

        assertEquals("слово", game.getHint());
    }

    private WordleGame gameWith(String answer, String... words) {
        WordleDictionary dict = new WordleDictionary();
        for (String w : words) dict.addWord(w);
        return new WordleGame(dict, log, answer);
    }
}
