package com.marksandspencer.extractor.utils;


import org.junit.jupiter.api.Test;

import static com.marksandspencer.extractor.utils.ReferenceDataUtils.as2PaddedIntegerString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class ReferenceDataUtilsTest {

    @Test
    public void testSizeDescriptionIdWithOneOrMoreDigitsHavingLeadingZeros() {
        assertThat(as2PaddedIntegerString("000009"), is("09"));
        assertThat(as2PaddedIntegerString("000019"), is("19"));
        assertThat(as2PaddedIntegerString("000119"), is("119"));
        assertThat(as2PaddedIntegerString("001119"), is("1119"));
        assertThat(as2PaddedIntegerString("011119"), is("11119"));
        assertThat(as2PaddedIntegerString("111119"), is("111119"));
    }

    @Test
    public void testSizeDescriptionIdWithHavingOnlyZeros() {
        assertThat(as2PaddedIntegerString("000000"), is("00"));
    }

}
