package com.marksandspencer.extractor.cache;

import org.apache.commons.lang.StringUtils;

public class SizeCacheUtil {

    public static String getSizeDescriptionId(String sizeDescriptionId) {
        String strPattern = "^0+(?!$)";
        String sizeDescriptionIdUpdated = null;
        String zeroStr = "0";

        if (StringUtils.isNotBlank(sizeDescriptionId)) {
            sizeDescriptionIdUpdated =   sizeDescriptionId.replaceAll(strPattern, "");
            if (sizeDescriptionIdUpdated.length() == 1) {
                sizeDescriptionIdUpdated = zeroStr + sizeDescriptionIdUpdated;
            }
        }
        return sizeDescriptionIdUpdated;
    }

}
