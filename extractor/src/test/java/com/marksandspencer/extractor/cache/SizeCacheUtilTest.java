package com.marksandspencer.extractor.cache;

import org.junit.Test;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

public class SizeCacheUtilTest {

    @Test
    public void testSizeDescriptionIdWithOneOrMoreDigitsHavingLeadingZeros() {
        assertThat(SizeCacheUtil.getSizeDescriptionId("000009"), is("09"));
        assertThat(SizeCacheUtil.getSizeDescriptionId("000019"), is("19"));
        assertThat(SizeCacheUtil.getSizeDescriptionId("000119"), is("119"));
        assertThat(SizeCacheUtil.getSizeDescriptionId("001119"), is("1119"));
        assertThat(SizeCacheUtil.getSizeDescriptionId("011119"), is("11119"));
        assertThat(SizeCacheUtil.getSizeDescriptionId("111119"), is("111119"));
    }

    @Test
    public void testSizeDescriptionIdWithHavingOnlyZeros() {
        assertThat(SizeCacheUtil.getSizeDescriptionId("000000"), is("00"));
    }

    @Test
    public void testSizeDescriptionIdWithHavingOnlyCharacters() {
        assertThat(SizeCacheUtil.getSizeDescriptionId("SIZE"), is("SIZE"));
    }

    @Test
    public void testSizeDescriptionIdWithHavingCharactersAndWithLeadingZeros() {
        assertThat(SizeCacheUtil.getSizeDescriptionId("00SIZE"), is("SIZE"));
    }
}
