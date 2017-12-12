package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.FreshChilled;
import com.marksandspencer.extractor.domain.persistence.FreshChilled.CatchweightType;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductCustomTax;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.ProductGroups.OrderType;
import com.marksandspencer.extractor.domain.persistence.ProductRestrictions;
import com.marksandspencer.extractor.domain.persistence.ProductSeason;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales.DisplayMethod;
import com.marksandspencer.extractor.domain.persistence.StrokeDescription;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.helper.product.ParserUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.common.CommonUtils.notEmptyCollection;
import static com.marksandspencer.helper.common.CommonUtils.trimField;
import static com.marksandspencer.helper.product.DateParserUtils.formatDate;
import static com.marksandspencer.helper.product.DateParserUtils.formatDateTime;
import static org.apache.commons.lang.StringUtils.isBlank;
import static org.apache.commons.lang.StringUtils.isEmpty;
import static org.apache.commons.lang.StringUtils.isNotBlank;

@Component
public class I0016UpdateParser {
    private static final String LOGGING_FIELD_PRODUCTID = "productId";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String SALES_ORG_UK = "1000";

    private static final String WHOLESALE_DISTRIBUTION_CHANNEL = "01";

    public List<Product> parseMessage(final I0016Message i0016Message) {
        try {
            final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(i0016Message);
            final List<Product> products = articles.stream().filter(this::isArticleToUpdate).map(article -> parseArticle(i0016Message, article)).collect(Collectors.toList());
            return products;
        } catch (Exception e) {
            logger.error("Articles could not be parsed", e);
            throw e;
        }
    }

    private Product parseArticle(final I0016Message message, final I0016Message.Article article) {
        try {
            final Product product = createProduct(message, article);
            final ProductCustomTax productCustomTax = createProductCustomTax(article);
            final ProductRestrictions productRestrictions = createProductRestrictions(article);
            final ProductSeason productSeason = createSeason(article);
            final ProductGroups productGroups = createProductGroups(article);
            final StoreDisplaySales storeDisplaySales = createStoreDisplaySales(article);
            final FreshChilled freshChilled = createFreshChilled(article);
            product.setProductCustomTax(productCustomTax);
            product.setProductRestrictions(productRestrictions);
            product.setSeason(productSeason);
            product.setGroups(productGroups);
            product.setStoreDisplaySales(storeDisplaySales);
            product.setFreshChilled(freshChilled);
            return product;
        } catch (Exception e) {
            logger.error("Article could not be parsed", e);
            throw e;
        } finally {
            MDC.remove(LOGGING_FIELD_PRODUCTID);
        }
    }

    /**
     * Create a ProductCustomTax object from the article attributes.
     *
     * @param article
     * 		the product to get the attributes from
     * @return a populated CustomTax object
     */
    private ProductCustomTax createProductCustomTax(final I0016Message.Article article) {
        final ProductCustomTax productCustomTax = new ProductCustomTax();
        productCustomTax.setCommodityCode(article.getCommodityCode());

        return productCustomTax;
    }

    private ProductRestrictions createProductRestrictions(final I0016Message.Article article) {
        final ProductRestrictions productRestrictions = new ProductRestrictions();

        productRestrictions.setAlcoholIndicator(article.containsAlcohol());
        return productRestrictions;
    }

    private ProductGroups createProductGroups(final I0016Message.Article article) {
        OrderType parsedOrderType = parseOrderType(article.getOrderType());

        ProductGroups productGroups = new ProductGroups();
        productGroups.setOrder(parsedOrderType);

        return productGroups;
    }

    private OrderType parseOrderType(final String orderType) {
        if (isBlank(orderType)) {
            return null;
        }

        OrderType mappedOrderType = ProductConstants.orderTypeMap.get(trimField(orderType));

        return mappedOrderType != null ? mappedOrderType : OrderType.NOT_DEFINED;
    }

    private StoreDisplaySales createStoreDisplaySales(final I0016Message.Article article) {
        DisplayMethod parsedDisplayMethod = parseDisplayMethod(article.getDisplayMethod());

        StoreDisplaySales storeDisplaySales = new StoreDisplaySales();
        if (parsedDisplayMethod != null) {
            storeDisplaySales.setDisplayMethod(parsedDisplayMethod);
        }
        return storeDisplaySales;
    }

    private DisplayMethod parseDisplayMethod(String displayMethod) {
        if (isBlank(displayMethod)) {
            return null;
        }

        DisplayMethod mappedDisplayMethod = ProductConstants.displayMethodMap.get(trimField(displayMethod));
        return mappedDisplayMethod != null ? mappedDisplayMethod : DisplayMethod.NOT_DEFINED;
    }

    private ProductSeason createSeason(final I0016Message.Article article) {
        // convert  season to the ProductSeason domain object
        ProductSeason season = null;
        final List<I0016Message.Season> seasons = article.getSeasonList();
        if (seasonsContainData(seasons)) {
            final List<ProductSeason> productSeasonList = seasons
                    .stream()
                    .filter(s -> s.getSeason() != null)
                    .map(i0016Season -> new ProductSeason(getSeasonCodeFromEnum(i0016Season), i0016Season.getSeasonYear()))
                    .collect(Collectors.toList());

            // sort to get the list starting at the latest season
            productSeasonList.sort((ProductSeason ps1, ProductSeason ps2) -> {
                int cmp = ps2.getYear().compareTo(ps1.getYear());
                if (cmp == 0) {
                    cmp = ps2.getSeason().compareTo(ps1.getSeason());
                }
                return cmp;
            });

            season = productSeasonList.get(0);
        }
        return season;
    }

    private static boolean seasonsContainData(final List<I0016Message.Season> seasons) {
        return seasons != null && seasons.stream().anyMatch(I0016UpdateParser::seasonContainsData);
    }

    private static boolean seasonContainsData(final I0016Message.Season season) {
        return season.getSeasonYear() != null;
    }

    private String getSeasonCodeFromEnum(final I0016Message.Season articleSeason) {
        //get first 2 characters of season eg SP17 -> SP
        return ProductEnums.SeasonCode.valueOf(articleSeason.getSeason().substring(0, 2)).toString();
    }

    private Product createProduct(final I0016Message i0016Message, final I0016Message.Article article) {
        final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
        final Product product = new Product();
        final Instant createdTime = (i0016Message.getHeader() != null && i0016Message.getHeader().getCreatedAt() != null)
                ? formatDateTime(i0016Message.getHeader().getCreatedAt()) : null;
        product.setCreatedTimestamp(createdTime);
        product.setProductId(article.getArticleNo());
        product.setProductCategory(ProductConstants.productCategoryMap.get(article.getArticleCategory()));
        product.setAssortmentListType(ProductConstants.assortmentListTypeMap.get(article.getAssortmentListType()));
        product.setProductDescriptions(createProductDescriptions(article));
        product.setVersion(createVersions(article));
        product.setTax(createTax(article));
        //product.setSeasons(createSeasons(article));
        product.setParentProductId(articleHeader.getParentArticleNo());
        product.setMerchandiseCat(articleHeader.getMerchandiseCat());
        product.setProductType((ProductConstants.productTypeMap.get(articleHeader.getArticleType()) == null ? ProductEnums.ProductType.NOT_DEFINED : ProductConstants.productTypeMap.get(articleHeader.getArticleType())));
        product.setStatus(article.getCreationStatus());
        product.setStrokeNumber(trimField(article.getStrokeNumber()));
        product.setColourDesc(trimField(article.getColourDesc()));
        product.setColourCode(trimField(article.getColourCode()));
        // If the article AnR field contains 1,2 or 3 then set outlets to Y, otherwise it will be N
        product.setOutletProduct(findIfOutlet(article.getaRMethodOutlets()));
        product.setConsumerInformation(createConsumerInformation(article));

        product.setBarcodes(findBarcodes(article));
        product.setSize(findSize(article));
        product.setEcomExclusive(findIfEcomExclusive(article.getEcomExclusiveIndicator()));
        // If barcode indicator comes as "X" or x set as true , else set as false
        product.setBarcodeIndicator(StringUtils.equalsIgnoreCase(article.getBarcodeIndicator() , "X"));
        product.setBaseTradeItemFormat(parseBaseTradeItemFormat(article.getBaseUoM()));
        product.setDemandPlanning(parseDemandPlanning(article.getDemandPlanning()));
        product.setStrokeDesc(createStrokeDescriptions(article));

        if (StringUtils.isNotEmpty(article.getTotalShelfLife())) {
            product.setProductLife(createProductLife(article));
        }

        if (notEmptyCollection(article.getHierarchyLevel())) {
            for (I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
                final String hierarchyLevel8 = "08";
                if (hierarchyLevel.getHierarchyLevel().equals(hierarchyLevel8)) {
                    product.setHierarchyLevel8(hierarchyLevel.getHierarchyNode());
                }
            }
        }

        return product;
    }

    private ProductEnums.BaseTradeItemFormat parseBaseTradeItemFormat(final String baseUoM) {
        if (baseUoM == null || isEmpty(baseUoM)) {
            return ProductEnums.BaseTradeItemFormat.NOT_DEFINED;
        }
        try {
            return ProductEnums.BaseTradeItemFormat.fromValue(baseUoM);
        } catch (final IllegalArgumentException ex) {
            return ProductEnums.BaseTradeItemFormat.UNKNOWN;
        }
    }

    private Product.ConsumerInformation createConsumerInformation(final I0016Message.Article article) {
        Product.ConsumerInformation consumerInformation = new Product.ConsumerInformation();
        consumerInformation.setAlcoholPercentage(convertToDouble(trimField(article.getAlcoholPercentage())));
        return consumerInformation;
    }

    private String findIfOutlet(final String aRMethodOutlets) {
        return aRMethodOutlets != null && trimField(aRMethodOutlets).matches("0*[123]0*") ? "Y" : "N";
    }

    private boolean findIfEcomExclusive(final String ecomExclusiveIndicator) {
        return ecomExclusiveIndicator != null && ecomExclusiveIndicator.equalsIgnoreCase("YES");
    }

    private List<Product.DemandPlanning> parseDemandPlanning(final List<I0016Message.DemandPlanning> unparsedDemandPlanning) {
        if (unparsedDemandPlanning == null) {
            return new ArrayList<Product.DemandPlanning>(0);
        }
        // Only saving non null objects
        return unparsedDemandPlanning.stream().filter(demandPlanning -> isValidCountry(demandPlanning.getCountry())).map(this::createProductDemandPlanning).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     * Only want to save a demand planning object if there is a status and activation date.
     * However if there is an object the country is a required attribute.
     *
     * @param demandPlanning
     *      xml values for demand planning object
     * @return null if no status/date else create object
     */
    private Product.DemandPlanning createProductDemandPlanning(final I0016Message.DemandPlanning demandPlanning) {
        final Product.DemandPlanning productDemandPlanning = new Product.DemandPlanning();
        productDemandPlanning.setCountry(parseCountry(demandPlanning.getCountry()));
        productDemandPlanning.setDemandPlanningStatus(parseDpStatus(demandPlanning.getStatus()));
        // Only set a date value if there is a valid date from XML.
        if (demandPlanning.getActivationDate() != null && !demandPlanning.getActivationDate().isEmpty() && !demandPlanning.getActivationDate().matches("^0*$")) {
            productDemandPlanning.setActivationDate(formatDate(demandPlanning.getActivationDate()));
        }
        if (productDemandPlanning.getDemandPlanningStatus() != null && productDemandPlanning.getActivationDate() != null) {
            return productDemandPlanning;
        }
        return null;
    }

    /**
     * If country value is null, empty or not in the constants map return NotDefined.
     * Else return the mapped Country value.
     * This is because DemandPlanning.Country is a required attribute.
     *
     * @param country
     *      xml message string
     * @return mapped value for db save
     */
    private String parseCountry(final String country) {
        if (country == null || isEmpty(country)) {
            return ProductEnums.NOT_DEFINED;
        }
        final String parsedCountry = ProductConstants.demandPlanningCountryMap.get(country);
        return parsedCountry != null ? parsedCountry : ProductEnums.NOT_DEFINED;
    }

    /**
     * If status value from xml message is null or empty return null back to the DP object.
     * It should not save any value if it is null.
     * Else try to map the value, if not found return the NotDefined status.
     *
     * @param status
     *      xml status string to parse
     * @return null if status not exist or status value
     */
    private ProductEnums.DemandPlanningStatus parseDpStatus(final String status) {
        if (status == null || isEmpty(status)) {
            return null;
        }
        final ProductEnums.DemandPlanningStatus parsedDemandPlanningStatus = ProductConstants.demandPlanningStatusMap.get(status);
        return parsedDemandPlanningStatus != null ? parsedDemandPlanningStatus : ProductEnums.DemandPlanningStatus.NOT_DEFINED;
    }

    private boolean isValidCountry(String country) {
        return StringUtils.isNotBlank(country)  && ProductConstants.demandPlanningCountryMap.get(country) != null;
    }

    private Product.ProductLife createProductLife(final I0016Message.Article article) {
        final Product.ProductLife productLife = new Product.ProductLife();
        productLife.setTotalShelfLife(StringUtils.isNotEmpty(article.getTotalShelfLife())
                ? article.getTotalShelfLife()
                : null );
        productLife.setPeriodIndicator(article.getPeriodIndicator() == null
                ? ProductEnums.PeriodIndicatorEnum.D
                : getPeriodIndicatorValueFromEnum(article.getPeriodIndicator()));
        return productLife;
    }

    private ProductEnums.PeriodIndicatorEnum getPeriodIndicatorValueFromEnum(final String input) {
        ProductEnums.PeriodIndicatorEnum periodIndicator = ProductEnums.PeriodIndicatorEnum.D;
        try {
            periodIndicator = ProductEnums.PeriodIndicatorEnum.valueOf(input);
        } catch (IllegalArgumentException exception) {
            logger.trace("Invalid period Indicator " + input);
            return ProductEnums.PeriodIndicatorEnum.NOT_DEFINED;
        }
        return periodIndicator;
    }

    private List<Product.Description> createProductDescriptions(final I0016Message.Article article) {
        final List<Product.Description> productDescriptions = new ArrayList<>();
        // This is the article description aka the 'long' description

        if (notEmptyCollection(article.getArticleDescription())) {

            Product.Description description = null;

            for (I0016Message.ArticleDescription articleDescription : article.getArticleDescription()) {
                if (articleDescription.getArticleDesc() != null) {
                    description = new Product.Description();
                    description.setTextDescType(ProductEnums.TextDescType.LONG);
                    description.setTextDesc(articleDescription.getArticleDesc());
                    description.setTextLanguage(articleDescription.getLangKeyIso() != null ? articleDescription.getLangKeyIso() : "EN");
                    productDescriptions.add(description);
                }
            }
        }

        // check if there is a base UoM
        // if so then will match it. if not then skip
        if (StringUtils.isNotBlank(article.getBaseUoM())) {
            if (notEmptyCollection(article.getUomList())) {
                for (I0016Message.Uom uom : article.getUomList()) {
                    if (StringUtils.equals(article.getBaseUoM(), uom.getUomName())
                            && uom.getUoMArtText() != null
                            && uom.getUoMArtText().getUoMArticleDesc() != null) {
                        final Product.Description description = new Product.Description();
                        description.setTextDesc(uom.getUoMArtText().getUoMArticleDesc());
                        description.setTextDescType(ProductEnums.TextDescType.TILL);
                        description.setTextLanguage(uom.getUoMArtText().getLangKeyIso());
                        productDescriptions.add(description);
                    }
                }
            }
        }
        return productDescriptions;
    }

    private List<Tax> createTax(final I0016Message.Article article) {
        final List<Tax> taxList = new ArrayList<>();

        if (notEmptyCollection(article.getTax())) {
            for (I0016Message.Tax i0016Tax : article.getTax()) {
                Tax tax = new Tax();
                tax.setCountry(i0016Tax.getDepCtryISO());

                tax.setOutputTax(extractOutputTax(i0016Tax));

                tax.setSplitTaxRate(extractSplitRateTax(i0016Tax.getSplitRateTax()));

                tax.setInputTaxIndicator(i0016Tax.getInputTaxInd());

                taxList.add(tax);
            }
        }
        return taxList;
    }

    private List<Version> createVersions(final I0016Message.Article article) {
        final List<Version> versions = new ArrayList<>();
        // check if there is a base UoM
        // if so then will match it. if not then skip
        if (StringUtils.isNotBlank(article.getBaseUoM())) {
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

                        if (uom.getFoodsUnitWeight() != null) {
                            version.setUnitNetWeight(convertToDouble(trimField(uom.getFoodsUnitWeight().getUnitNetWeight())));

                            version.setDrainedWeight(convertToDouble(trimField(uom.getFoodsUnitWeight().getPackNetContent())));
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

                        comparativePricing.setValue(convertToDouble(trimField(article.getNetContents())));

                        comparativePricing.setUnitsOfComparison(article.getContentUnitISO());
                        version.setComparativePricing(comparativePricing);

                        versions.add(version);
                    }
                }
            }
        }
        return versions;
    }

    private List<Tax.SplitTaxRate> extractSplitRateTax(final List<I0016Message.SplitRateTax> i0016SplitRateTaxList) {
        final List<Tax.SplitTaxRate> splitTaxRateList = new ArrayList<>();
        if (notEmptyCollection(i0016SplitRateTaxList)) {

            Tax.SplitTaxRate splitTaxRate = null;

            for (I0016Message.SplitRateTax i0016SplitRateTax : i0016SplitRateTaxList) {
                splitTaxRate = new Tax.SplitTaxRate();

                splitTaxRate.setCategoryValue(i0016SplitRateTax.getTaxCategory());
                splitTaxRate.setClassificationValue(i0016SplitRateTax.getTaxClassification());

                splitTaxRate.setPercentage(convertToDouble(trimField(i0016SplitRateTax.getProductPercentage())));

                splitTaxRateList.add(splitTaxRate);
            }
        }

        return splitTaxRateList;
    }

    private List<Tax.OutputTax> extractOutputTax(final I0016Message.Tax i0016Tax) {
        final List<Tax.OutputTax> outputTaxList = new ArrayList<>();

        if (i0016Tax.getOutputTaxCat1() != null) {
            outputTaxList.add(createOutputTax(1, i0016Tax.getOutputTaxCat1(), i0016Tax.getOutputTaxClass1()));
        }

        if (i0016Tax.getOutputTaxCat2() != null) {
            outputTaxList.add(createOutputTax(2, i0016Tax.getOutputTaxCat2(), i0016Tax.getOutputTaxClass2()));
        }

        if (i0016Tax.getOutputTaxCat3() != null) {
            outputTaxList.add(createOutputTax(3, i0016Tax.getOutputTaxCat3(), i0016Tax.getOutputTaxClass3()));
        }

        if (i0016Tax.getOutputTaxCat4() != null) {
            outputTaxList.add(createOutputTax(4, i0016Tax.getOutputTaxCat4(), i0016Tax.getOutputTaxClass4()));
        }

        if (i0016Tax.getOutputTaxCat5() != null) {
            outputTaxList.add(createOutputTax(5, i0016Tax.getOutputTaxCat5(), i0016Tax.getOutputTaxClass5()));
        }

        if (i0016Tax.getOutputTaxCat6() != null) {
            outputTaxList.add(createOutputTax(6, i0016Tax.getOutputTaxCat6(), i0016Tax.getOutputTaxClass6()));
        }

        if (i0016Tax.getOutputTaxCat7() != null) {
            outputTaxList.add(createOutputTax(7, i0016Tax.getOutputTaxCat7(), i0016Tax.getOutputTaxClass7()));
        }

        return outputTaxList;
    }

    private Tax.OutputTax createOutputTax(final int outputTaxType, final String category, final String classification) {
        final Tax.OutputTax outputTax = new Tax.OutputTax();
        outputTax.setOutputTaxType(outputTaxType);
        outputTax.setCategory(category);
        outputTax.setClassification(classification);

        return outputTax;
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
                        logger.trace("Unrecognised BarcodeType Ignoring: TypeCode:" + ean.getIntlArticleNoCat() + "product: " + article.getArticleNo());
                }
            }
        }
    }

    private Map<ProductEnums.BarcodeType, String> findBarcodes(final I0016Message.Article article) {
        final Map<ProductEnums.BarcodeType, String> barcodes = new HashMap<>();
        if (notEmptyCollection(article.getUomList())) {
            for (final I0016Message.Uom uom : article.getUomList()) {
                if (notEmptyCollection(uom.getEan())) {
                    for (final I0016Message.Ean ean : uom.getEan()) {
                        if (ean.getIntlArticleNo() != null && ean.getIntlArticleNoCat() != null) {
                            //Barcode info found in ProductConstants
                            switch (ean.getIntlArticleNoCat().toUpperCase()) {
                                case "Z1":
                                case "Z2":
                                case "Z9":
                                case "ZA":
                                    barcodes.put(ProductEnums.BarcodeType.UPC, ean.getIntlArticleNo());
                                    break;
                                case "Z3":
                                    barcodes.put(ProductEnums.BarcodeType.SHORTCODE, ean.getIntlArticleNo());
                                    break;
                                case "Z4":
                                case "Z5":
                                case "Z6":
                                case "Z7":
                                case "Z8":
                                case "ZE":
                                    barcodes.put(ProductEnums.BarcodeType.EAN13, ean.getIntlArticleNo());
                                    break;
                                case "ZB":
                                case "ZC":
                                    barcodes.put(ProductEnums.BarcodeType.EAN8, ean.getIntlArticleNo());
                                    break;
                                default:
                                    barcodes.put(ProductEnums.BarcodeType.NOT_DEFINED, ean.getIntlArticleNo());
                                    logger.trace("Unrecognised BarcodeType Ignoring: TypeCode:" + ean.getIntlArticleNoCat() + "product: " + article.getArticleNo());
                            }
                        } else {
                            logger.error("EAN Object missing parameters  CAT:" + ean.getIntlArticleNoCat() + "  NO: " + ean.getIntlArticleNo() + " product: " + article.getArticleNo());
                        }
                    }
                }
            }
        }
        return barcodes;
    }

    private Product.Size findSize(final I0016Message.Article article) {
        final Product.Size size = new Product.Size();
        size.setPrimarySizeDesc(trimField(article.getPrimarySizeDesc()));
        size.setPrimarySizePosition(convertToInteger(trimField(article.getPrimarySizeIndex())));
        size.setSecondarySizeDesc(trimField(article.getSecondarySizeDesc()));
        size.setSecondarySizePosition(convertToInteger(trimField(article.getSecondarySizeIndex())));
        return size;
    }

    private boolean isArticleToUpdate(final I0016Message.Article article) {
        MDC.put(LOGGING_FIELD_PRODUCTID, article.getArticleNo());
        if (ParserUtils.articleShouldBeSaved(article) && ParserUtils.isArticleCategoryToProcess(article.getArticleCategory())) {
            return true;
        } else {
            logger.info("Product should not be saved due to filters.");
            MDC.remove(LOGGING_FIELD_PRODUCTID);
            return false;
        }
    }

    public double convertToDouble(final String number) {
        if (number != null) {
            try {
                return Double.parseDouble(number);
            } catch (NumberFormatException e) {
                logger.trace("Error whilst converting to double", e);
                return 0.0;
            }
        }
        return 0.0;
    }

    public int convertToInteger(final String number) {
        if (number != null) {
            try {
                return Integer.parseInt(number);
            } catch (NumberFormatException e) {
                logger.trace("Error whilst converting to int", e);
                return 0;
            }
        }
        return 0;
    }

    private List<StrokeDescription> createStrokeDescriptions(final I0016Message.Article article) {
        final List<StrokeDescription> strokeDescriptions = new ArrayList<>();
        if (StringUtils.isNotBlank(article.getBaseUoM()) && notEmptyCollection(article.getUomList())) {
            for (final I0016Message.Uom uom : article.getUomList()) {
                if (StringUtils.equals(article.getBaseUoM(), uom.getUomName())
                        && uom.getUoMArtText() != null
                        && uom.getUoMArtText().getUoMArticleDesc() != null) {


                    if (notEmptyCollection(article.getArticleDescription())) {

                        StrokeDescription strokeDescription = null;

                        for (final I0016Message.ArticleDescription articleDescription : article.getArticleDescription()) {
                            strokeDescription = new StrokeDescription();
                            strokeDescription.setLanguage(articleDescription.getLangKeyIso() != null ? articleDescription.getLangKeyIso() : "EN");
                            strokeDescription.setDescription(uom.getUoMArtText().getUoMArticleDesc());
                            strokeDescriptions.add(strokeDescription);
                        }

                    }
                }
            }
        }
        return strokeDescriptions;
    }

    private FreshChilled createFreshChilled(final I0016Message.Article article) {
        FreshChilled freshChilled = new FreshChilled();
        freshChilled.setTillcard(isNotBlank(article.getTillCardInd()));
        if (notEmptyCollection(article.getPosList())) {
            for (I0016Message.Pos pos : article.getPosList()) {
                if (pos.getSalesOrg() != null && pos.getSalesOrg().equals(SALES_ORG_UK)
                        && pos.getDistrributionChannel() != null && pos.getDistrributionChannel().equals(WHOLESALE_DISTRIBUTION_CHANNEL)) {
                    freshChilled.setTypeCode(isNotBlank(pos.getScalesGroup()));
                    CatchweightType parsedCatchweightType = parseCatchweightType(pos.getUnitType());
                    if (parsedCatchweightType != null) {
                        freshChilled.setCatchweightType(parsedCatchweightType);
                    }
                }
            }
        }
        return freshChilled;
    }

    private CatchweightType parseCatchweightType(String catchweightType) {
        if (isBlank(catchweightType)) {
            return null;
        }
        CatchweightType mappedCatchweightType = ProductConstants.catchweightTypeMap.get(trimField(catchweightType));
        return mappedCatchweightType != null ? mappedCatchweightType : CatchweightType.NOT_DEFINED;
    }
}