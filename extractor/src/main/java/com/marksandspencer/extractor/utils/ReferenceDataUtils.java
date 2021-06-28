package com.marksandspencer.extractor.utils;

import static java.lang.Integer.parseInt;
import static java.lang.String.format;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class ReferenceDataUtils {

    public static String as2PaddedIntegerString(String anyPaddedIntegerString) {
        return isBlank(anyPaddedIntegerString) ? null : format("%02d", parseInt(anyPaddedIntegerString));
    }

}
