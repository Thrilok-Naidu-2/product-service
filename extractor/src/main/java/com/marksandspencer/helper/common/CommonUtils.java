package com.marksandspencer.helper.common;

import java.util.Collection;

/*
 Utility file for common reusable functions
 */

public class CommonUtils {

    public static boolean notEmptyCollection(final Collection collection) {
        return  (collection != null && !collection.isEmpty()) ? true : false;

    }

    public static String trimField(final String field) {
        return (field == null || field.isEmpty()) ? field : field.trim();
    }

    public static String nullToEmpty(final String field) {
        return (field == null ) ? "" : field;
    }
}
