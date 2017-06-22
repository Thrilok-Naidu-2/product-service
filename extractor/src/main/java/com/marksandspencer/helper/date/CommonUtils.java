package com.marksandspencer.helper.date;

import java.util.Collection;

/*
 Utility file for common reusable functions
 */

public class CommonUtils {

    public static boolean notEmptyCollection(final Collection collection) {
        if (collection != null && !collection.isEmpty()) {
            return true;
        } else {
            return false;
        }
    }

    public static String trimField(final String field) {
        return (field == null || field.isEmpty()) ? field : field.trim();
    }
}
