package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.exception.ValidationException;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class ParserUtilsTest {

    private static final String VALIDATION_EXCEPTION_MESSAGE = "Product not saved due to invalid article number.";

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsWrongFormat() {
        ValidationException ex = assertThrows(ValidationException.class, () -> {
            ParserUtils.isValidArticleNumber(I0016MessageCreator.createBareMinimumArticle("aaaa"));
        });
        assertEquals(VALIDATION_EXCEPTION_MESSAGE, ex.getMessage());
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsEmpty() {
        ValidationException ex = assertThrows(ValidationException.class, () -> {
            ParserUtils.isValidArticleNumber(I0016MessageCreator.createBareMinimumArticle(""));
        });
        assertEquals(VALIDATION_EXCEPTION_MESSAGE, ex.getMessage());
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsNull() {
        ValidationException ex = assertThrows(ValidationException.class, () -> {
            ParserUtils.isValidArticleNumber(I0016MessageCreator.createBareMinimumArticle(null));
        });
        assertEquals(VALIDATION_EXCEPTION_MESSAGE, ex.getMessage());
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsSpaceValue() {
        ValidationException ex = assertThrows(ValidationException.class, () -> {
            ParserUtils.isValidArticleNumber(I0016MessageCreator.createBareMinimumArticle(" "));
        });
        assertEquals(VALIDATION_EXCEPTION_MESSAGE, ex.getMessage());
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsMixedCharacters() {
        ValidationException ex = assertThrows(ValidationException.class, () -> {
            ParserUtils.isValidArticleNumber(I0016MessageCreator.createBareMinimumArticle("s1s1s1s1"));
        });
        assertEquals(VALIDATION_EXCEPTION_MESSAGE, ex.getMessage());
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsCorrectValue() throws ValidationException {
        assertTrue(ParserUtils.isValidArticleNumber(I0016MessageCreator.createBareMinimumArticle("909008098090")));
    }

}
