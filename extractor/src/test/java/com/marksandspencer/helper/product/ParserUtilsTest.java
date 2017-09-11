package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.util.I0016MessageCreatorHelper;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ParserUtilsTest {

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsWrongFormat() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreatorHelper.createBareMinimumArticle("aaaa")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsEmpty() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreatorHelper.createBareMinimumArticle("")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsNull() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreatorHelper.createBareMinimumArticle(null)));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsSpaceValue() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreatorHelper.createBareMinimumArticle(" ")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsMixedCharacters() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreatorHelper.createBareMinimumArticle("s1s1s1s1")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsCorrectValue() {
        assertTrue(ParserUtils.articleShouldBeSaved(I0016MessageCreatorHelper.createBareMinimumArticle("909008098090")));
    }

}
