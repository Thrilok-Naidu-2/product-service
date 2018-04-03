package com.marksandspencer.extractor.cache;

public class SizeCacheUtil {

    public static String getSizeDescriptionId(String sizeDescriptionId) {
        String strPattern = "^0+(?!$)";
        String sizeDescriptionIdUpdated = null;
        String zeroStr = "0";

        sizeDescriptionIdUpdated =   sizeDescriptionId.replaceAll(strPattern, "");
        if (sizeDescriptionIdUpdated.length() == 1) {
            sizeDescriptionIdUpdated = zeroStr + sizeDescriptionIdUpdated;
        }

        return sizeDescriptionIdUpdated;
    }

}
