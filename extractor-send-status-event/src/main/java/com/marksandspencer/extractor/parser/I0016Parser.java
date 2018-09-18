package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.helper.product.ParserUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;
import static com.marksandspencer.utils.xstream.CommonUtils.trimField;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Component
public class I0016Parser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final CommonUtils commonUtils;


    @Autowired
    public I0016Parser(CommonUtils commonUtils) {
        this.commonUtils = commonUtils;
    }

    public List<Product> parseMessage(final I0016Message i0016Message) {
        try {
            final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(i0016Message);
            final List<Product> products = articles.stream().map(article -> parseArticle(i0016Message, article)).collect(Collectors.toList());
            return products;
        } catch (Exception e) {
            logger.error("Articles could not be parsed", e);
            throw e;
        }
    }



    private Product parseArticle(final I0016Message message, final I0016Message.Article article) {
        try {
            final Product product = createProduct(message, article);
            // validate
            return product;
        } catch (Exception e) {
            logger.error("Article could not be parsed", e);
            throw e;
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
        }
    }

    private Product createProduct(final I0016Message i0016Message, final I0016Message.Article article) {
        final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
        Product product = new Product();
        product = createRequiredProductAttributes(i0016Message, article, product);

        product.setVersion(createVersions(article));
        return product;
    }

    private Product createRequiredProductAttributes(final I0016Message i0016Message, final I0016Message.Article article, final Product product) {
        final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
        product.setProductId((String) commonUtils.requiredFieldConversion(article.getArticleNo(), "ArticleNo"));
        product.setLastUpdatedSource(getLastUpdatedSource(i0016Message));
        product.setAssortmentListType(ParserUtils.parseAssortmentListType(article.getAssortmentListType()));
        product.setStatus((String) commonUtils.requiredShortFieldConversion(article.getCreationStatus(), "CreationStatus"));
        return product;
    }

    private Instant getLastUpdatedSource(final I0016Message i0016Message) {
		String createdAt = i0016Message.getHeader() != null ? i0016Message.getHeader().getCreatedAt() : null;
		return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
	}

    private List<Version> createVersions(final I0016Message.Article article) {
        final List<Version> versions = new ArrayList<>();
        // check if there is a base UoM
        // if so then will match it. if not then skip
        if (isNotBlank(article.getBaseUoM())) {
            if (notEmptyCollection(article.getUomList())) {
                for (final I0016Message.Uom uom : article.getUomList()) {
                    if (StringUtils.equals(article.getBaseUoM(), uom.getUomName())) {
                        final Version version = new Version();
                        version.setVersion(0); //default value whilst we wait for info about where to get data from
                        version.setDepth(uom.getLength());
                        version.setHeight(uom.getHeight());
                        version.setWidth(uom.getWidth());
                        version.setUnitsOfDimension(uom.getUoDiso());
                        version.setVolume(uom.getVolume());
                        version.setUnitsOfVolume(uom.getVolumeUoMiso());
                        version.setGrossWeight(uom.getGrossWeight());

                        if (article.getFoodsUnitWeight() != null) {
                            version.setUnitNetWeight(convertToDouble(trimField(article.getFoodsUnitWeight().getUnitNetWeight())));

                            version.setDrainedWeight(convertToDouble(trimField(article.getFoodsUnitWeight().getPackNetContent())));
                        }

                        version.setUnitsOfWeight(uom.getWeightUoMiso());

                        final Version.Barcodes barcodes = new Version.Barcodes();
                        final List<String> shortCode = new ArrayList<>();
                        final List<String> ean13 = new ArrayList<>();
                        final List<String> ean8 = new ArrayList<>();
                        final List<String> upc = new ArrayList<>();

                        extractBarcode(article, uom, shortCode, ean13, ean8, upc);

                        barcodes.setShortCode(shortCode);
                        barcodes.setEan13(ean13);
                        barcodes.setEan8(ean8);
                        barcodes.setUpc(upc);
                        version.setBarcodes(barcodes);

                        final Version.ComparativePricing comparativePricing = new Version.ComparativePricing();

                        comparativePricing.setValue(convertToDouble(trimField(article.getCompPriceUnit())));

                        comparativePricing.setUnitsOfComparison(article.getContentUnitISO());
                        version.setComparativePricing(comparativePricing);

                        versions.add(version);
                    }
                }
            }
        }
        return versions;
    }

    private void extractBarcode(final I0016Message.Article article, final I0016Message.Uom uom, final List<String> shortCode,
                                final List<String> ean13, final List<String> ean8, final List<String> upc) {

        if (uom.getEan() != null) {
            for (final I0016Message.Ean ean : uom.getEan()) {
                switch (ean.getIntlArticleNoCat().toUpperCase()) {
                    case "Z1":
                    case "Z2":
                    case "Z9":
                    case "ZA":
                        upc.add(ean.getIntlArticleNo());
                        break;
                    case "Z3":
                        shortCode.add(ean.getIntlArticleNo());
                        break;
                    case "Z4":
                    case "Z5":
                    case "Z6":
                    case "Z7":
                    case "Z8":
                    case "ZE":
                        ean13.add(ean.getIntlArticleNo());
                        break;
                    case "ZB":
                    case "ZC":
                        ean8.add(ean.getIntlArticleNo());
                        break;
                    default:
                        logger.warn("Unrecognised BarcodeType Ignoring: TypeCode:" + ean.getIntlArticleNoCat() + "product: " + article.getArticleNo());
                        break;
                }
            }
        }
    }

    public double convertToDouble(final String number) {
        if (number != null) {
            try {
                return Double.parseDouble(number);
            } catch (NumberFormatException e) {
                return LoggingConstants.DOUBLE_NOT_DEFINED;
            }
        }
        return LoggingConstants.DOUBLE_NOT_DEFINED;
    }


}

