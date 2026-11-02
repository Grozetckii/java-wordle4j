package ru.yandex.practicum;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WordleDictionaryTest {

    private WordleDictionary dictionary;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
    }

    @Test
    @DisplayName("Список слов не null, если объект WordleDictionary не null")
    void wordListIsNotNull_whenWordleDictionaryObjectIsCreated() {
        Assertions.assertNotNull(dictionary.getWords());
    }

    @Test
    @DisplayName("Не добавлять слово, если оно пустое")
    void shouldNotAddWord_whenItIsNullOrBlank() {
        String nullWord = null;
        String blankWord = "  ";

        dictionary.addWord(nullWord);
        dictionary.addWord(blankWord);

        Assertions.assertTrue(dictionary.getWords().isEmpty());
    }

    @Test
    @DisplayName("Не добавлять слово, если оно содержит больше или меньше 5 букв")
    void shouldNotAddWord_whenItContainsMoreOrLessThan5Letters() {
        String nullWord = "Тест";
        String blankWord = "Practicum";

        dictionary.addWord(nullWord);
        dictionary.addWord(blankWord);

        Assertions.assertTrue(dictionary.getWords().isEmpty());
    }

    @Test
    @DisplayName("Не добавлять слово, если оно содержит не русские буквы")
    void shouldNotAddWord_whenItContainsNonRussianLetters() {
        String nullWord = "words";
        String blankWord = "cлово";

        dictionary.addWord(nullWord);
        dictionary.addWord(blankWord);

        Assertions.assertTrue(dictionary.getWords().isEmpty());
    }

    @Test
    @DisplayName("Добавить слово без пробелов по бокам, если они изначально есть")
    void shouldAddWordWithoutSpacesOnSides_whenWordContainsThem() {
        String word = " слово ";

        dictionary.addWord(word);

        Assertions.assertEquals("слово", dictionary.getWords().getFirst());
    }

    @Test
    @DisplayName("При добавлении слова с буквами в верхнем регистре, добавить слово в нижнем регистре")
    void shouldAddWordInLowercase_whenItHasUppercaseLetters() {
        String nullWord = "Слово";
        String blankWord = "СЛОВО";

        dictionary.addWord(nullWord);
        dictionary.addWord(blankWord);

        Assertions.assertEquals("слово", dictionary.getWords().getFirst());
        Assertions.assertEquals("слово", dictionary.getWords().get(1));
    }

    @Test
    @DisplayName("При добавлении слова заменить ё на е, если слово содержит ё")
    void shouldBeReplacedWithAnEquivalentOneLetter_whenAddingWordContainingLetterThatIsNotInGameAlphabet() {
        String word = "ёжики";

        dictionary.addWord(word);

        Assertions.assertEquals("ежики", dictionary.getWords().getFirst());
    }
}
