package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.exception.InvalidStatusChangeException;
import com.marksandspencer.extractor.exception.ValidationException;
import com.marksandspencer.utils.logging.LoggingConstants;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

/*
 * Utility File to hold all common business methods
 */
public class ParserUtils {

    private static final List<String> UPC_BARCODE_INTL_ARTICLE_NOCAT_LIST = Arrays.asList("Z1", "Z2", "Z9", "ZA", "ZF");

    public static List<I0016Message.Article> getArticlesFromI0016Message(final I0016Message message) {
        List<I0016Message.Article> articles = Collections.emptyList();
        if (i0016MessageNotEmpty(message)) {
            final I0016Message.ArticleHeader articleHeader = message.getPayload().getArticleHeader();
            articles = getArticlesFromArticleHeader(articleHeader);
        }
        return articles;
    }

    private static List<I0016Message.Article> getArticlesFromArticleHeader(final I0016Message.ArticleHeader header) {
        final List<I0016Message.Article> articles = header.getArticles();
        return notEmptyCollection(articles) ? articles : Collections.emptyList();
    }

    /**
     * We want to only process certain category types. This has been defined by use cases.
     *
     * @param articleCategory
     * 		the category Id from the product.
     * @return true if the article should be processed
     */

    public static boolean isArticleCategoryToProcess(final String articleCategory) throws ValidationException {
        if (StringUtils.equals(articleCategory, "00")
                || StringUtils.equals(articleCategory, "02")
                || StringUtils.equals(articleCategory, "10")) {
            return true;
        } else {
            throw new ValidationException("Product not saved due to article category " + articleCategory);
        }

    }

    public static boolean isValidArticleNumber(final I0016Message.Article article) throws ValidationException {
        if (article.getArticleNo() != null && article.getArticleNo().matches("\\d+")) {
            return true;
        } else {
            throw new ValidationException("Product not saved due to invalid article number.");
        }
    }

    public static boolean isCreationStatusToProcess(final I0016Message.Article article, Product existingProductInDB) throws ValidationException {
        if (articleShouldBeSavedByCreationStatus(article) || articleShouldBeDeletedByStatus(article)) {
            return true;
        } else {
            if (existingProductInDB == null) {
                throw new ValidationException("Product not saved due to status " + article.getCreationStatus());
            } else {
                throw new InvalidStatusChangeException("Product: " + existingProductInDB.getProductId() + " not saved due to status change from " + existingProductInDB.getStatus() + " to " + article.getCreationStatus());
            }
        }
    }

    public static boolean articleShouldBeSavedByCreationStatus(final I0016Message.Article article) {
        return ProductConstants.STATUS_CODES_AVAILABLE.contains(article.getCreationStatus());
    }

    public static boolean articleShouldBeDeletedByStatus(final I0016Message.Article article) {
        return ProductConstants.STATUS_CODES_DELETE.contains(article.getCreationStatus());
    }

    private static boolean i0016MessageNotEmpty(final I0016Message message) {
        return message.getPayload() != null
                && message.getPayload().getArticleHeader() != null
                && message.getPayload().getArticleHeader().getArticles() != null
                && message.getPayload().getArticleHeader().getArticles().size() > 0;
    }

    public static boolean articleHasUpcBarcode(final I0016Message.Article article) {
        final List<I0016Message.Uom> uomList = article.getUomList();
        return uomList != null && uomList.stream().anyMatch(ParserUtils::uomHasUpcBarcode);
    }

    private static boolean uomHasUpcBarcode(final I0016Message.Uom uom) {
        final List<I0016Message.Ean> eanList = uom.getEan();
        return eanList != null && eanList.stream().anyMatch(ean -> isNotBlank(ean.getIntlArticleNo()) && UPC_BARCODE_INTL_ARTICLE_NOCAT_LIST.contains(ean.getIntlArticleNoCat()));
    }

    /**
     * Assortment List Type is a required attribute so we want to set a default value and log if it is missing.
     *
     * @param assortmentListType
     *         from the xml in a code form that we will map
     * @return an enum value
     */
    public static ProductEnums.AssortmentListType parseAssortmentListType(final String assortmentListType) {
        if (isBlank(assortmentListType) || ProductConstants.assortmentListTypeMap.get(assortmentListType) == null) {
            LoggingConstants.logRequiredAttributeMsg("AssortmentListType");
            return ProductEnums.AssortmentListType.NOT_DEFINED;
        }

        return ProductConstants.assortmentListTypeMap.get(assortmentListType);
    }

}
