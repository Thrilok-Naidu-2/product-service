package com.marksandspencer.helper.product;

import org.apache.commons.lang.StringUtils;

/*
 * Utitlity File to hold all common business methods
 */
public class ProductUtils {


    /**
     * We want to only process certain category types. This has been defined by use cases.
     *
     * @param articleCategory
     * 		the category Id from the product.
     * @return true if the article should be processed
     */

    public static boolean isArticleCategoryToProcess(final String articleCategory) {
        return StringUtils.equals(articleCategory, "00")
                || StringUtils.equals(articleCategory, "02")
                || StringUtils.equals(articleCategory, "10");
    }

}
