package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.BillOfMaterial;
import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.Customs;
import com.marksandspencer.extractor.domain.persistence.DeliveryData;
import com.marksandspencer.extractor.domain.persistence.DeliveryMethodEnums;
import com.marksandspencer.extractor.domain.persistence.FreshChilled;
import com.marksandspencer.extractor.domain.persistence.Hierarchies;
import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.ProductGroups.OrderType;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.domain.persistence.ProductProperties;
import com.marksandspencer.extractor.domain.persistence.ProductRestrictions;
import com.marksandspencer.extractor.domain.persistence.ProductSeason;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales.DisplayMethod;
import com.marksandspencer.extractor.domain.persistence.StrokeDescription;
import com.marksandspencer.extractor.domain.persistence.Supplier;
import com.marksandspencer.extractor.domain.persistence.Tariff;
import com.marksandspencer.extractor.domain.persistence.Tariffs;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.enums.BomUnitQuantityEnum;
import com.marksandspencer.extractor.enums.HazardousMaterialDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeEnum;
import com.marksandspencer.extractor.exception.InvalidStatusChangeException;
import com.marksandspencer.extractor.exception.ValidationException;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.service.ReferenceDataService;
import com.marksandspencer.helper.product.ParserUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.marksandspencer.utils.datetime.DateParserUtils.formatDate;
import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;
import static com.marksandspencer.utils.xstream.CommonUtils.trimField;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Optional.of;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.springframework.util.StringUtils.isEmpty;

@Component
public class I0016UpdateParser {

    private static final String LANGUAGE_EN = "EN";

    public static final String HIERARCHY_LEVEL = "08";

    public static final String HIERARCHY_ID_MS = "MS";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final CommonUtils commonUtils;

    private final ReferenceDataService referenceDataService;

    private static final String VALUE_X = "X";

    private static final String TEXT_ID = "02";

    @Autowired
    private ProductRepository productRepository;

    List<String> parentArticlewithInvalidStatus;



    @Autowired
    public I0016UpdateParser(CommonUtils commonUtils, ReferenceDataService referenceDataService) {
        this.commonUtils = commonUtils;
        this.referenceDataService = referenceDataService;
    }

    public List<Product> parseMessage(final I0016Message i0016Message) {
        try {
            String parentArticleNo = i0016Message.getPayload().getArticleHeader().getParentArticleNo();
            parentArticlewithInvalidStatus = new ArrayList<>();
            final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(i0016Message);
            final List<Product> products = articles.stream().filter(article -> isArticleToUpdate(article, parentArticleNo)).map(article -> parseArticle(i0016Message, article)).collect(Collectors.toList());
            return products;
        } catch (Exception e) {
            logger.error("Articles could not be parsed", e);
            throw e;
        }
    }



    private Product parseArticle(final I0016Message message, final I0016Message.Article article) {
        try {
            final Product product = createProduct(message, article);
            final Customs customs = createCustoms(article);
            final ProductRestrictions productRestrictions = createProductRestrictions(article);
            final ProductSeason productSeason = createSeason(article);
            final ProductGroups productGroups = createProductGroups(message, article);
            final StoreDisplaySales storeDisplaySales = createStoreDisplaySales(message, article);
            final FreshChilled freshChilled = createFreshChilled(article);
            final List<Colour> colourList = createColour(article);
            final LegacySize legacySize = createLegacySize(article);
            final List<Product.Pack> productPacks = createPack(message, article);
            product.setCustoms(customs);
            product.setProductRestrictions(productRestrictions);
            product.setSeason(productSeason);
            product.setGroups(productGroups);
            product.setStoreDisplaySales(storeDisplaySales);
            product.setFreshChilled(freshChilled);
            product.setColours(colourList);
            product.setLegacySize(legacySize);
            product.setSuppliers(createSuppliers(message, article, product.getProductCategory()));
            product.setPack(productPacks);
            product.setProperties(createProductProperties(article));
            product.setDeliveryData(createDeliveryMethodData(article));
            product.setProductHierarchies(createProductHierarchies(article));

            // validate
            return product;
        } catch (Exception e) {
            logger.error("Article could not be parsed", e);
            throw e;
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_ASSORTMENTLISTTYPE);
        }
    }

    private DeliveryData createDeliveryMethodData(final I0016Message.Article article) {
        DeliveryData deliveryDataObj = null;
        if (isNotBlank(article.getAssortmentListType()) && ("B".equals(article.getAssortmentListType())) && isNotBlank(article.getStorageConditions())) {
            deliveryDataObj = new DeliveryData();
            deliveryDataObj.setDeliveryMethod(article.getStorageConditions());
            deliveryDataObj.setDelMethDesc(parseDeliveryMethod(article.getStorageConditions()));
            if (isNotBlank(article.getDeliveryMethod())) {
                deliveryDataObj.setFutureDeliveryMethod(article.getDeliveryMethod());
                deliveryDataObj.setFutDelMethDesc(ProductConstants.futureDeliveryMethodDescMap.get(article.getDeliveryMethod()));
            }

            if (isNotBlank(article.getDeliveryMethodStartDate())) {
                deliveryDataObj.setFutDelMethDate(formatDate(article.getDeliveryMethodStartDate()));
            }
        }
        return deliveryDataObj;
    }

    private DeliveryMethodEnums.DeliveryType parseDeliveryMethod(String storageCondition) {
        if (isBlank(storageCondition)) {
            return null;
        }
        final DeliveryMethodEnums.DeliveryType mappedDeliveryType = ProductConstants.deliveryMethodDescMap.get(trimField(storageCondition));
        return mappedDeliveryType != null ? mappedDeliveryType : DeliveryMethodEnums.DeliveryType.NOT_DEFINED;
    }

    private Customs createCustoms(final I0016Message.Article article) {
        Customs customs = null;
        if (notEmptyCollection(article.getTariffTypes()) || !StringUtils.isBlank(article.getCommodityCode())) {
            customs = new Customs();
            customs.setCommodityCode(article.getCommodityCode());
            customs.setTariffs(createTariffs(article.getTariffTypes()));
        }
        return customs;
    }

    private List<Tariffs> createTariffs(List<I0016Message.TariffType> tariffTypes) {
        if (!notEmptyCollection(tariffTypes)) {
            return null;
        }
        return tariffTypes.stream().map(tariffType -> parseTariffType(tariffType)).collect(Collectors.toList());
    }

    public Tariffs parseTariffType(I0016Message.TariffType tariffType) {
        if (null == tariffType) {
            return null;
        }
        Tariffs tariffs = new Tariffs();
        tariffs.setFunction(tariffType.getFunction());
        tariffs.setCountryCode(tariffType.getCountryCode());
        tariffs.setRecordType(parseRecordType(tariffType.getRecordType()));
        tariffs.setRecordTypeDescription(parseRecordTypeDescriptions(tariffType.getRecordTypeDescription()));
        tariffs.setTariff(createTariff(tariffType.getTariffCodes()));
        return tariffs;
    }

    private List<Tariff> createTariff(List<I0016Message.TariffCode> tariffCodes) {
        if (!notEmptyCollection(tariffCodes)) {
            return null;
        }
        return tariffCodes.stream().map(tariffCode -> parseTariffCode(tariffCode)).collect(Collectors.toList());
    }

    public Tariff parseTariffCode(I0016Message.TariffCode tariffCode) {
        if (null == tariffCode) {
            return null;
        }
        Tariff tariff = new Tariff();
        tariff.setStartDate((LocalDate) commonUtils.requiredFieldConversion(tariffCode.getStartDate(), "StartDate", LocalDate.class));
        tariff.setEndDate((LocalDate) commonUtils.requiredFieldConversion(tariffCode.getEndDate(), "EndDate", LocalDate.class));
        tariff.setTariffCode(tariffCode.getTariffCode());
        return tariff;
    }

    private RecordTypeEnum parseRecordType(String recordType) {
        if (isBlank(recordType)) {
            return null;
        }
        final RecordTypeEnum mappedRecordType = ProductConstants.recordTypeEnumMap.get(trimField(recordType));
        return mappedRecordType != null ? mappedRecordType : RecordTypeEnum.NOT_DEFINED;
    }

    private RecordTypeDescriptionEnum parseRecordTypeDescriptions(String recordTypeDescription) {
        if (isBlank(recordTypeDescription)) {
            return null;
        }
        final RecordTypeDescriptionEnum mappedRecordTypeDescription = ProductConstants.recordTypeDescriptionEnumMap.get(trimField(recordTypeDescription));
        return mappedRecordTypeDescription != null ? mappedRecordTypeDescription : RecordTypeDescriptionEnum.NOT_DEFINED;
    }

    private ProductRestrictions createProductRestrictions(final I0016Message.Article article) {
        ProductRestrictions productRestrictions = null;

        if (notEmptyCollection(article.getSite())) {
            productRestrictions = new ProductRestrictions();
            productRestrictions.setAgeRestriction(article.getSite().stream().filter(ar -> !StringUtils.isBlank(ar.getAgeRestrictionCode()) && isValidCountry(ar.getCountry())).map(this::createProductRestrictionsAgeRestriction).collect(Collectors.toList()));

            if (productRestrictions.getAgeRestriction() == null || productRestrictions.getAgeRestriction().isEmpty()) {
                productRestrictions = null;
            }
        }

        return productRestrictions;
    }

    private ProductRestrictions.AgeRestriction createProductRestrictionsAgeRestriction(I0016Message.Site i0016AgeRestriction) {

        ProductRestrictions.AgeRestriction ageRestriction = new ProductRestrictions.AgeRestriction();
        ageRestriction.setCountry(ProductConstants.iso2DigitCountryCodeMap.get(i0016AgeRestriction.getCountry()));
        ageRestriction.setValue(convertToInteger(i0016AgeRestriction.getAgeRestrictionCode()));

        return ageRestriction;
    }

    private ProductGroups createProductGroups(final I0016Message message, final I0016Message.Article article) {
        ProductGroups productGroups = new ProductGroups();

        final OrderType parsedOrderType = parseOrderType(article.getOrderType());

        productGroups.setOrder(parsedOrderType);
        productGroups.setHospOrderingGrpID(message.getPayload().getArticleHeader().getHospOrderingGrpID());
        //if (parsedOrderType != null) {

        //}

        return productGroups;
    }

    private OrderType parseOrderType(final String orderType) {
        if (isBlank(orderType)) {
            return null;
        }

        OrderType mappedOrderType = ProductConstants.orderTypeMap.get(trimField(orderType));

        return mappedOrderType != null ? mappedOrderType : OrderType.NOT_DEFINED;
    }

    /**
     * Create storeDisplaySales object. Try to add hospStkMoveType.
     * Parse display method.
     * If there is a value, set it and then attempt to find values for coupon and service warranty.
     *
     * @param message
     *         needed for hospStk value.
     * @param article
     *         contains the raw values for store display sales attributes.
     * @return empty object or populated object
     */
    private StoreDisplaySales createStoreDisplaySales(final I0016Message message, final I0016Message.Article article) {

        final StoreDisplaySales storeDisplaySales = new StoreDisplaySales();
        storeDisplaySales.setHospStkMovementType(parseHospStkType(message));

        final DisplayMethod parsedDisplayMethod = parseDisplayMethod(article.getDisplayMethod());

        if (parsedDisplayMethod != null) {
            storeDisplaySales.setDisplayMethod(parsedDisplayMethod);
            if (notEmptyCollection(article.getPosList())) {
                for (I0016Message.Pos pos : article.getPosList()) {
                    if (checkPosSegmentUK(pos.getSalesOrg(), pos.getDistrributionChannel())) {
                        storeDisplaySales.setCouponAccepted(isCouponAccepted(pos.getCouponAcceptInd()));
                        storeDisplaySales.setServiceWarranty(isServiceWarranty(pos.getServiceWarranty()));
                    }
                }
            }
        }
        return storeDisplaySales;
    }

    /**
     *
     * <p>If there is no xml value or it's empty, return null.
     * If xml matches valid value return the corresponding HospStkMoveType.
     * If there is value that doesn't match, ignore the field.
     * </p>
     *
     * @param message contains article header and hosp stock type
     * @return null or HospStkMoveType
     */
    private StoreDisplaySales.HospStkMoveType parseHospStkType(final I0016Message message) {
        final String xmlHospType = message.getPayload().getArticleHeader().getHospStkMovementType();

        if (xmlHospType == null || isEmpty(xmlHospType)) {
            return null;
        }

        // automatic and manual has been taken from the schema.
        switch (xmlHospType.toUpperCase()) {
            case ProductConstants.HOSP_STK_MOVE_TYPE_CODE_AUTOMATIC:
                return StoreDisplaySales.HospStkMoveType.AUTOMATIC;
            case ProductConstants.HOSP_STK_MOVE_TYPE_CODE_MANUAL:
                return StoreDisplaySales.HospStkMoveType.MANUAL;
            default:
                return null;
        }
    }

    private DisplayMethod parseDisplayMethod(String displayMethod) {
        if (isBlank(displayMethod)) {
            return null;
        }

        final DisplayMethod mappedDisplayMethod = ProductConstants.displayMethodMap.get(trimField(displayMethod));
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

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    public void setProductRepository(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private Product createProduct(final I0016Message i0016Message, final I0016Message.Article article) {
        final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
        Product product = new Product();
        product = createRequiredProductAttributes(i0016Message, article, product);

        product.setVersion(createVersions(article));
        //product.setSeasons(createSeasons(article));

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
        product.setBarcodeIndicator(StringUtils.equalsIgnoreCase(article.getBarcodeIndicator(), VALUE_X));
        product.setBaseTradeItemFormat(parseBaseTradeItemFormat(article.getBaseUoM()));
        product.setDemandPlanning(parseDemandPlanning(article.getSite()));
        product.setStrokeDesc(createStrokeDescriptions(article));
        product.setSuspendedDate(createSuspendedDate(article));
        product.setLegacyProductId(fetchLegacyProductId(article));
        product.setBrandId(trimField(article.getBrandId()));
        product.setBrandDesc(trimField(article.getBrandDesc()));
        product.setPriceBandCategoryDesc(trimField(article.getPriceBandCategoryDesc()));

        if (isNotBlank(article.getTotalShelfLife())) {
            product.setProductLife(createProductLife(article));
        }

        return product;
    }

    private Product createRequiredProductAttributes(final I0016Message i0016Message, final I0016Message.Article article, final Product product) {
        final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
        product.setProductId((String) commonUtils.requiredFieldConversion(article.getArticleNo(), "ArticleNo"));
        product.setCreatedOn((LocalDate) commonUtils.requiredFieldConversion(article.getCreatedOn(), "CreatedOn", LocalDate.class));
        product.setLastUpdatedSource(getLastUpdatedSource(i0016Message));
        product.setSourceTransactionId(getSourceTransactionId(i0016Message));
        product.setOffset(MDC.get("offset"));
        product.setPartition(MDC.get("partition"));
        product.setMessageId(getMessageId(i0016Message));
        product.setProductCategory(parseProductCategory(article.getArticleCategory()));
        product.setParentProductId((String) commonUtils.requiredFieldConversion(articleHeader.getParentArticleNo(), "ParentArticleNo"));
        product.setProductType(parseProductType(articleHeader.getArticleType()));
        product.setAssortmentListType(ParserUtils.parseAssortmentListType(article.getAssortmentListType()));
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_ASSORTMENTLISTTYPE, product.getAssortmentListType().toString());
        product.setProductDescriptions(createProductDescriptions(article));
        product.setMerchandiseCat((String) commonUtils.requiredFieldConversion(articleHeader.getMerchandiseCat(), "MerchandiseCat"));
        product.setHierarchyLevel8((String) commonUtils.requiredFieldConversion(getHierarchyLevel8(article), "HierarchyLevel-08"));
        product.setStatus((String) commonUtils.requiredShortFieldConversion(article.getCreationStatus(), "CreationStatus"));
        product.setTax(createTax(article));
        product.setHierarchies(createHierarchies(i0016Message, article));
        product.setBoms(createBillOfMaterials(article));
        return product;
    }

    private HazardousMaterialDescriptionEnum getHazardousMaterialDescription(String hazardousMaterialNo) {
        if (hazardousMaterialNo != null && !LoggingConstants.STRING_NOT_DEFINED.equals(hazardousMaterialNo)) {
            return ProductConstants.hazardousMaterialDescriptionMap.get(hazardousMaterialNo);
        }
        return HazardousMaterialDescriptionEnum.NOT_DEFINED;
    }

    private String formatHazardousMaterialNo(String hazardousMaterialNo) {
        if (hazardousMaterialNo != null) {
            String formattedHazardousMaterialNo = hazardousMaterialNo.replaceAll("^0+", "");
            return ProductConstants.hazardousMaterialDescriptionMap.get(formattedHazardousMaterialNo) != null ? formattedHazardousMaterialNo : LoggingConstants.STRING_NOT_DEFINED;
        }
        return LoggingConstants.STRING_NOT_DEFINED;
    }

    private Instant getLastUpdatedSource(final I0016Message i0016Message) {
        String createdAt = i0016Message.getHeader() != null ? i0016Message.getHeader().getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
    }

    private String getSourceTransactionId(final I0016Message i0016Message) {
        String sourceTransactionId = i0016Message.getHeader() != null && i0016Message.getHeader().getIntegrationExtension() != null ? i0016Message.getHeader().getIntegrationExtension().getiDocNum() : null;
        return (String) commonUtils.requiredFieldConversion(sourceTransactionId, "IDocNum");
    }

    private String getMessageId(final I0016Message i0016Message) {
        String messageId = i0016Message.getHeader() != null ? i0016Message.getHeader().getMessageId() : null;
        return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
    }

    /**
     * Product Category is a required attribute so we want to set a default value and log if it is missing.
     *
     * @param articleCategory
     *         from the xml in a code form that we will map
     *
     * @return an enum value
     */
    private ProductEnums.ProductCategory parseProductCategory(final String articleCategory) {
        if (StringUtils.isBlank(articleCategory) || ProductConstants.productCategoryMap.get(articleCategory) == null) {
            LoggingConstants.logRequiredAttributeMsg("ArticleCategory");
            return ProductEnums.ProductCategory.NOT_DEFINED;
        }

        return ProductConstants.productCategoryMap.get(articleCategory);
    }


    /**
     * Product Type is a required attribute so we want to set a default value and log if it is missing.
     *
     * @param articleType
     *         from the xml in a code form that we will map
     * @return an enum value
     */

    private ProductEnums.ProductType parseProductType(final String articleType) {
        if (StringUtils.isBlank(articleType) || ProductConstants.productTypeMap.get(articleType) == null) {
            LoggingConstants.logRequiredAttributeMsg("ArticleType");
            logger.info("Not defined article type " + articleType);
            return ProductEnums.ProductType.NOT_DEFINED;
        }
        return ProductConstants.productTypeMap.get(articleType);
    }

    private ProductEnums.BaseTradeItemFormat parseBaseTradeItemFormat(final String baseUoM) {
        if (StringUtils.isBlank(baseUoM)) {
            return ProductEnums.BaseTradeItemFormat.NOT_DEFINED;
        }
        if (Stream.of("EA", "KG", "L").anyMatch(baseUoM::equalsIgnoreCase)) {

            return ProductConstants.baseTradeItemFormatMap.get(baseUoM);

        }

        return ProductEnums.BaseTradeItemFormat.UNKNOWN;
    }

    private Product.ConsumerInformation createConsumerInformation(final I0016Message.Article article) {
        Product.ConsumerInformation consumerInformation = null;
        Double alcoholPercentage = isNotBlank(article.getAlcoholPercentage()) ? convertToDouble(trimField(article.getAlcoholPercentage())) : null;
        Double numberOfServings = parseNumberOfServings(article.getUomList());
        if (alcoholPercentage != null || numberOfServings != null) {
            consumerInformation = new Product.ConsumerInformation();
            consumerInformation.setAlcoholPercentage(alcoholPercentage);
            consumerInformation.setNumberOfServings(numberOfServings);
        }

        return consumerInformation;
    }

    private Double parseNumberOfServings(List<I0016Message.Uom> uomList) {
        Double numberOfServings = null;
        if (uomList != null) {
            for (I0016Message.Uom uom : uomList) {
                if (uom.getUomName() != null && trimField(uom.getUomName()).equalsIgnoreCase(ProductConstants.UoM_POR)) {
                    try {
                        double baseUoMNumerator = convertToDouble(trimField(uom.getUomToBaseUoMNumerator()));
                        double baseUoMDenominator = convertToDouble(trimField(uom.getUoMToBaseUoMDenominator()));

                        if (baseUoMNumerator != LoggingConstants.DOUBLE_NOT_DEFINED && baseUoMDenominator != LoggingConstants.DOUBLE_NOT_DEFINED) {
                            numberOfServings = roundToDecimalScale(baseUoMDenominator / baseUoMNumerator, 3);
                        }

                    } catch (Exception e) {
                        logger.info("Unable to calculate NumberOfServings " + e);
                    }
                    break;
                }
            }
        }
        return numberOfServings;
    }



    private String findIfOutlet(final String aRMethodOutlets) {
        return aRMethodOutlets != null && trimField(aRMethodOutlets).matches("0*[123]0*") ? "Y" : "N";
    }

    private boolean findIfEcomExclusive(final String ecomExclusiveIndicator) {
        return ecomExclusiveIndicator != null && ecomExclusiveIndicator.equalsIgnoreCase("YES");
    }

    private String getHierarchyLevel8(final I0016Message.Article article) {
        String hierarchyLevel8 = "";
        if (notEmptyCollection(article.getHierarchyLevel())) {
            for (final I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
                final String hierarchyLevel8Number = "08";
                if (hierarchyLevel.getHierarchyLevel().equals(hierarchyLevel8Number)) {
                    return hierarchyLevel.getHierarchyNode();
                }
            }
        }
        return hierarchyLevel8;
    }

    private List<Product.DemandPlanning> parseDemandPlanning(final List<I0016Message.Site> unparsedDemandPlanning) {
        List<Product.DemandPlanning> demandPlanning = null;
        if (notEmptyCollection(unparsedDemandPlanning)) {
            // Only saving non null objects
            demandPlanning = unparsedDemandPlanning.stream().map(this::createProductDemandPlanning).filter(Objects::nonNull).collect(Collectors.toList());
        }
        return notEmptyCollection(demandPlanning) ? demandPlanning : null;
    }

    /**
     * Only want to save a demand planning object if the site starts with Z1.
     * However if there is an object the country is a required attribute.
     *
     * @param demandPlanning
     *         xml values for demand planning object
     * @return null if no valid country else create object
     */
    private Product.DemandPlanning createProductDemandPlanning(final I0016Message.Site demandPlanning) {
        Product.DemandPlanning productDemandPlanning = null;
        LocalDate activateDate = null;
        LocalDate orderStartDate = null;
        LocalDate orderEndDate = null;

        // country is valid if begins with Z1
        if (demandPlanning.getCountry().startsWith(ProductConstants.VALID_SITE_PREFIX)) {
            final String countryCode = commonUtils.requiredShortFieldConversion(ProductConstants.iso2DigitCountryCodeMap.get(demandPlanning.getCountry()), "Site/Site");
            final ProductEnums.DemandPlanningStatus demandPlanningStatus = parseDpStatus(demandPlanning.getStatus());
            final String salesProfile = isNotBlank(demandPlanning.getSalesProfile()) ? demandPlanning.getSalesProfile() : null;
            final String salesProfileDesc = isNotBlank(demandPlanning.getSalesProfileDesc()) ? demandPlanning.getSalesProfileDesc() : null;

            // Only set a date value if there is a valid date from XML.
            if (isNotBlank(demandPlanning.getActivationDate()) && !demandPlanning.getActivationDate().matches("^0*$")) {
                activateDate = formatDate(demandPlanning.getActivationDate());
            }
            if (isNotBlank(demandPlanning.getOrderStartDate()) && !demandPlanning.getOrderStartDate().matches("^0*$")) {
                orderStartDate = formatDate(demandPlanning.getOrderStartDate());
            }

            if (isNotBlank(demandPlanning.getOrderEndDate()) && !demandPlanning.getOrderEndDate().matches("^0*$")) {
                orderEndDate = formatDate(demandPlanning.getOrderEndDate());
            }

            //If countryCode is ND along with all other invalid values then will not create demand planning object
            if (!(countryCode.equals(LoggingConstants.STRING_SHORT_NOT_DEFINED) && (demandPlanningStatus == null || demandPlanningStatus.equals(ProductEnums.DemandPlanningStatus.NOT_DEFINED)) && activateDate == null && salesProfile == null && salesProfileDesc == null)) {
                productDemandPlanning = new Product.DemandPlanning();
                productDemandPlanning.setCountry(countryCode);
                productDemandPlanning.setDemandPlanningStatus(demandPlanningStatus);
                productDemandPlanning.setActivationDate(activateDate);
                productDemandPlanning.setSalesProfile(salesProfile);
                productDemandPlanning.setSalesProfileDesc(salesProfileDesc);
                productDemandPlanning.setActiveForOrderingStart(orderStartDate);
                productDemandPlanning.setActiveForOrderingEnd(orderEndDate);
            }

        }
        return productDemandPlanning;
    }

    /**
     * If status value from xml message is null or empty return null back to the DP object.
     * It should not save any value if it is null.
     * Else try to map the value, if not found return the NotDefined status.
     *
     * @param status
     *         xml status string to parse
     * @return null if status not exist or status value
     */
    private ProductEnums.DemandPlanningStatus parseDpStatus(final String status) {
        if (StringUtils.isBlank(status)) {
            return null;
        }
        final ProductEnums.DemandPlanningStatus parsedDemandPlanningStatus = ProductConstants.demandPlanningStatusMap.get(status);
        return parsedDemandPlanningStatus != null ? parsedDemandPlanningStatus : ProductEnums.DemandPlanningStatus.NOT_DEFINED;
    }

    private boolean isValidCountry(String country) {
        return isNotBlank(country) && ProductConstants.iso2DigitCountryCodeMap.get(country) != null;
    }

    private Product.ProductLife createProductLife(final I0016Message.Article article) {
        final Product.ProductLife productLife = new Product.ProductLife();
        productLife.setTotalShelfLife(isNotBlank(article.getTotalShelfLife())
                ? article.getTotalShelfLife()
                : null);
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
                    description.setTextDesc((String) commonUtils.requiredFieldConversion(articleDescription.getArticleDesc(), "UoMArticleDesc"));
                    description.setTextLanguage(articleDescription.getLangKeyIso() != null ? articleDescription.getLangKeyIso() : LANGUAGE_EN);
                    productDescriptions.add(description);
                }
            }
        }

        // removing check for base UoM
        // if so then will match it. if not then skip
        if (notEmptyCollection(article.getUomList())) {
            article.getUomList().forEach(uom -> {
                if (notEmptyCollection(uom.getUoMArtTextList())) {
                    I0016Message.UoMArtText uomArtText = uom.getUoMArtTextList()
                            .stream()
                            .filter(uomArtTxt -> uomArtTxt != null && uomArtTxt.getUoMArticleDesc() != null
                                    && StringUtils.equals(uomArtTxt.getTextId(), TEXT_ID) && LANGUAGE_EN.equals(uomArtTxt.getLangKeyIso()))
                            .findFirst()
                            .orElse(null);

                    if (uomArtText == null) {
                        uomArtText = uom.getUoMArtTextList()
                                .stream()
                                .filter(uomArtTxt -> uomArtTxt != null && uomArtTxt.getUoMArticleDesc() != null
                                        && StringUtils.equals(uomArtTxt.getTextId(), TEXT_ID))
                                .findFirst()
                                .orElse(null);

                    }

                    if (uomArtText != null) {
                        final Product.Description description = new Product.Description();
                        description.setTextDesc((String) commonUtils.requiredFieldConversion(uomArtText.getUoMArticleDesc(), "UoMArticleDesc"));
                        description.setTextDescType(ProductEnums.TextDescType.TILL);
                        description.setTextLanguage(uomArtText.getLangKeyIso() != null ? uomArtText.getLangKeyIso() : LANGUAGE_EN);
                        productDescriptions.add(description);
                    }
                }
            });
        }

        return productDescriptions;
    }

    private List<Tax> createTax(final I0016Message.Article article) {
        List<Tax> taxList = null;

        if (notEmptyCollection(article.getTax())) {
            taxList = new ArrayList<>();
            for (final I0016Message.Tax i0016Tax : article.getTax()) {
                Tax tax = new Tax();

                tax.setOutputTax(extractOutputTax(i0016Tax));
                tax.setSplitTaxRate(extractSplitRateTax(i0016Tax.getSplitRateTax()));
                tax.setInputTaxIndicator(i0016Tax.getInputTaxInd());
                if (notEmptyCollection(tax.getOutputTax()) || notEmptyCollection(tax.getSplitTaxRate()) || isNotBlank(tax.getInputTaxIndicator())) {
                    tax.setCountry((String) commonUtils.requiredShortFieldConversion(i0016Tax.getDepCtryISO(), "DepCtryISO"));
                    taxList.add(tax);
                }
            }
        }
        return taxList;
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
                        version.setDepth(uom.getLength());
                        version.setHeight(uom.getHeight());
                        version.setWidth(uom.getWidth());
                        version.setUnitsOfDimension(uom.getUoDiso());
                        version.setVolume(uom.getVolume());
                        version.setUnitsOfVolume(uom.getVolumeUoMiso());
                        version.setGrossWeight(uom.getGrossWeight());
                        version.setUnitsOfWeight(uom.getWeightUoMiso());

                        final Version.Barcodes barcodes = new Version.Barcodes();
                        final List<String> shortCode = new ArrayList<>();
                        final List<String> ean13 = new ArrayList<>();
                        final List<String> ean8 = new ArrayList<>();
                        final List<String> upc = new ArrayList<>();
                        final List<String> upcA = new ArrayList<>();

                        extractBarcode(article, uom, shortCode, ean13, ean8, upc, upcA);

                        barcodes.setShortCode(shortCode);
                        barcodes.setEan13(ean13);
                        barcodes.setEan8(ean8);
                        barcodes.setUpc(upc);
                        barcodes.setUpcA(upcA);
                        version.setBarcodes(barcodes);

                        final Version.ComparativePricing comparativePricing = new Version.ComparativePricing();

                        comparativePricing.setValue(convertToDouble(trimField(article.getCompPriceUnit())));

                        comparativePricing.setUnitsOfComparison(article.getContentUnitISO());
                        version.setComparativePricing(comparativePricing);
                        setFoodsUnitWeight(article, version, versions);

                    }
                }
            }
        }
        return versions;
    }

    private void setFoodsUnitWeight(final I0016Message.Article article, Version version, List<Version> versions) {
        int versionId = 0;
        List<I0016Message.FoodsUnitWeight> foodsUnitWeights = new ArrayList<>();

        if (article.getFoodsUnitWeight() != null && !article.getFoodsUnitWeight().isEmpty() && checkIsSiteBlankPresent(article)) {
            article.getFoodsUnitWeight().stream().forEach(foodsUnitWeight -> {
                if (((foodsUnitWeight.getSite().isEmpty()) || (isBlank(foodsUnitWeight.getSite())))) {
                    if (!checkFoodUnitWeightExistForStartDate(foodsUnitWeights, foodsUnitWeight.getStartDate())) {
                        foodsUnitWeights.add(foodsUnitWeight);
                    } else {
                        logger.info("Product which has duplicate startdate for the site blank" + " " + article.getArticleNo());
                    }
                }
            });

            if (!(foodsUnitWeights.isEmpty())) {

                Collections.sort(foodsUnitWeights, new Comparator<I0016Message.FoodsUnitWeight>() {
                    public int compare(I0016Message.FoodsUnitWeight p1, I0016Message.FoodsUnitWeight p2) {
                        return formatDate(p1.getStartDate()).compareTo(formatDate(p2.getStartDate()));
                    }
                });

                I0016Message.FoodsUnitWeight foodsUnitWeightIndex = foodsUnitWeights.stream().filter(foodsUnitWeight -> findCurrentDateVersion(foodsUnitWeight)).findFirst().orElse(null);

                if (null != foodsUnitWeightIndex) {
                    version.setRepStartDate(formatDate(foodsUnitWeightIndex.getStartDate()));
                    version.setRepEndDate(formatDate(foodsUnitWeightIndex.getEndDate()));
                    version.setUnitNetWeight(convertToInteger(foodsUnitWeightIndex.getUnitNetWeight()));
                    version.setDrainedWeight(convertToInteger(foodsUnitWeightIndex.getPackNetContent()));
                }

                version.setVersion(versionId);
                versions.add(version);

                foodsUnitWeights.stream().forEach(foodsUnitWeight -> {
                    Version versionCopy = new Version();
                    try {
                        versionCopy = (Version) version.clone();
                        versionCopy.setVersion(convertToInteger(foodsUnitWeight.getStartDate()));
                        versionCopy.setUnitNetWeight(convertToInteger(foodsUnitWeight.getUnitNetWeight()));
                        versionCopy.setDrainedWeight(convertToInteger(foodsUnitWeight.getPackNetContent()));
                        versionCopy.setRepStartDate(formatDate(foodsUnitWeight.getStartDate()));
                        versionCopy.setRepEndDate(formatDate(foodsUnitWeight.getEndDate()));
                        versions.add(versionCopy);
                    } catch (CloneNotSupportedException e) {
                        logger.warn("Article could not be parsed", e);
                    }

                });
            } else {
                version.setVersion(versionId);
                versions.add(version);
            }


        } else {
            version.setVersion(versionId);
            versions.add(version);
        }

    }

    private boolean findCurrentDateVersion(I0016Message.FoodsUnitWeight foodsUnitWeight) {

        if (((LocalDate.now().isAfter(formatDate(foodsUnitWeight.getStartDate()))) && (LocalDate.now().isBefore(formatDate(foodsUnitWeight.getEndDate()))))
                || (LocalDate.now().isEqual(formatDate(foodsUnitWeight.getStartDate()))) || (LocalDate.now().isEqual(formatDate(foodsUnitWeight.getEndDate())))) {
            return true;
        }
        return false;
    }

    private boolean checkIsSiteBlankPresent(final I0016Message.Article article) {

        return article
                .getFoodsUnitWeight()
                .stream()
                .filter(foodsUnitWeight -> foodsUnitWeight.getSite().isEmpty())
                .findFirst()
                .isPresent();
    }

    private boolean checkFoodUnitWeightExistForStartDate(List<I0016Message.FoodsUnitWeight> foodsUnitWeights, String startDate) {

        return foodsUnitWeights.size() > 0 && foodsUnitWeights
                .stream()
                .filter(foodsUnitWeight -> foodsUnitWeight.getStartDate().equals(startDate))
                .findFirst()
                .isPresent();

    }

    private List<Tax.SplitTaxRate> extractSplitRateTax(final List<I0016Message.SplitRateTax> i0016SplitRateTaxList) {
        List<Tax.SplitTaxRate> splitTaxRateList = null;
        if (notEmptyCollection(i0016SplitRateTaxList)) {
            splitTaxRateList = new ArrayList<>();

            Tax.SplitTaxRate splitTaxRate = null;

            for (I0016Message.SplitRateTax i0016SplitRateTax : i0016SplitRateTaxList) {
                splitTaxRate = new Tax.SplitTaxRate();

                splitTaxRate.setCategoryValue((String) commonUtils.requiredShortFieldConversion(i0016SplitRateTax.getTaxCategory(), "SplitTax-TaxCategory"));
                splitTaxRate.setClassificationValue((String) commonUtils.requiredShortFieldConversion(i0016SplitRateTax.getTaxClassification(), "SplitTax-TaxClassification"));

                splitTaxRate.setPercentage((double) commonUtils.requiredFieldConversion(i0016SplitRateTax.getProductPercentage(), "SplitTax-ProductPercentage", Double.class));

                splitTaxRateList.add(splitTaxRate);
            }
        }

        return splitTaxRateList;
    }

    private List<Tax.OutputTax> extractOutputTax(final I0016Message.Tax i0016Tax) {
        List<Tax.OutputTax> outputTaxList = null;

        if (isOutPutTaxAvailable(i0016Tax.getOutputTaxCat1(), i0016Tax.getOutputTaxCat2(), i0016Tax.getOutputTaxCat3(), i0016Tax.getOutputTaxCat4(), i0016Tax.getOutputTaxCat5(), i0016Tax.getOutputTaxCat6(), i0016Tax.getOutputTaxCat7())) {
            outputTaxList = new ArrayList<>();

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
        }



        return outputTaxList;
    }

    private Tax.OutputTax createOutputTax(final int outputTaxType, final String category, final String classification) {
        final Tax.OutputTax outputTax = new Tax.OutputTax();
        outputTax.setOutputTaxType(outputTaxType);
        outputTax.setCategory((String) commonUtils.requiredShortFieldConversion(category, "OutputTaxCat" + outputTaxType));
        outputTax.setClassification((String) commonUtils.requiredShortFieldConversion(classification, "OutputTaxClass" + outputTaxType));

        return outputTax;
    }

    private boolean isOutPutTaxAvailable(String... values) {
        for (String value : values) {
            if (value != null) {
                return true;
            }
        }

        return false;
    }

    private void extractBarcode(final I0016Message.Article article, final I0016Message.Uom uom, final List<String> shortCode,
                                final List<String> ean13, final List<String> ean8, final List<String> upc, final List<String> upcA) {

        if (uom.getEan() != null) {
            for (final I0016Message.Ean ean : uom.getEan()) {
                switch (ean.getIntlArticleNoCat().toUpperCase()) {
                    case "Z1":
                    case "Z2":
                    case "Z9":
                    case "ZA":
                    case "ZF":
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
                    case "ZI":
                    case "ZV":
                        ean13.add(ean.getIntlArticleNo());
                        break;
                    case "ZB":
                    case "ZC":
                        ean8.add(ean.getIntlArticleNo());
                        break;
                    case "ZD":
                        upcA.add(ean.getIntlArticleNo());
                        break;
                    default:
                        logger.info("Unrecognised BarcodeType Ignoring: TypeCode:" + ean.getIntlArticleNoCat() + "product: " + article.getArticleNo());
                        break;
                }
            }
        }
    }

    private Map<ProductEnums.BarcodeType, String> findBarcodes(final I0016Message.Article article) {
        final Map<ProductEnums.BarcodeType, String> barcodes = new HashMap<>();
        if (notEmptyCollection(article.getUomList())) {
            for (final I0016Message.Uom uom : article.getUomList()) {
                if (StringUtils.equals(article.getBaseUoM(), uom.getUomName())) {
                    if (uom.getMainIntlArticleNo() != null) {
                        barcodes.put(ProductEnums.BarcodeType.UPC, uom.getMainIntlArticleNo());
                    }
                    if (notEmptyCollection(uom.getEan())) {
                        for (final I0016Message.Ean ean : uom.getEan()) {
                            if (ean.getIntlArticleNo() != null && ean.getIntlArticleNoCat() != null) {
                                //Barcode info found in ProductConstants
                                switch (ean.getIntlArticleNoCat().toUpperCase()) {
                                    case "Z1":
                                    case "Z2":
                                    case "Z9":
                                    case "ZA":
                                    case "ZF":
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
                                    case "ZI":
                                    case "ZV":
                                        barcodes.put(ProductEnums.BarcodeType.EAN13, ean.getIntlArticleNo());
                                        break;
                                    case "ZB":
                                    case "ZC":
                                        barcodes.put(ProductEnums.BarcodeType.EAN8, ean.getIntlArticleNo());
                                        break;
                                    case "ZD":
                                        barcodes.put(ProductEnums.BarcodeType.UPCA, ean.getIntlArticleNo());
                                        break;
                                    default:
                                        logger.info("Unrecognised BarcodeType Ignoring: TypeCode:" + ean.getIntlArticleNoCat() + "product: " + article.getArticleNo());
                                }
                            } else {
                                logger.info("EAN Object missing parameters  CAT:" + ean.getIntlArticleNoCat() + "  NO: " + ean.getIntlArticleNo() + " product: " + article.getArticleNo());
                            }
                        }
                    }
                }
            }
        }
        return barcodes;
    }

    private Product.Size findSize(final I0016Message.Article article) {
        final String primSizeRange = article.getPrimSizeRange();
        final String primSizeIndex = article.getPrimarySizeIndex();
        final String secSizeRange = article.getSecSizeRange();
        final String secSizeIndex = article.getSecondarySizeIndex();
        final ProductEnums.ProductCategory productCategory = parseProductCategory(article.getArticleCategory());
        final ProductEnums.AssortmentListType assortmentListType = ParserUtils.parseAssortmentListType(article.getAssortmentListType());

        if (isSizeNotAvailable(article)) {
            return null;
        }

        final Product.Size size = new Product.Size();
        setPrimarySize(size, primSizeRange, primSizeIndex, productCategory, assortmentListType);
        setSecondarySize(size, secSizeRange, secSizeIndex);

        return size;
    }

    private void setPrimarySize(final Product.Size size, final String primSizeRange, String primSizeIndex, final ProductEnums.ProductCategory productCategory, final ProductEnums.AssortmentListType assortmentListType) {

        if (isNotBlank(primSizeRange) && isNotBlank(primSizeIndex)) {
            com.marksandspencer.extractor.domain.persistence.referencedata.Size primarySizeRefData = referenceDataService.getPrimarySize(primSizeRange, primSizeIndex);
            if (primarySizeRefData != null) {

                int position = isSingleArticle(productCategory, assortmentListType) ? ProductConstants.INTEGER_ONE : convertToInteger(primarySizeRefData.getPosition());
                size.setPrimarySizePosition(position);

                String description = isSingleArticle(productCategory, assortmentListType) ? ProductConstants.ONE_SIZE : (String) commonUtils.requiredFieldConversion(getSizeDescriptionText(primarySizeRefData), "description");
                size.setPrimarySizeDesc(description);
            } else {
                logger.info("Primary Size reference Data is not found for Range: " + primSizeRange + " and Index: " + primSizeIndex);
                setDefaultPrimarySizeValues(size);
            }
        } else {
            logger.info("Primary size cannot be set because size range and/or index is missing from the message. Range: " + primSizeRange + ", Index: " + primSizeIndex);
            setDefaultPrimarySizeValues(size);
        }

    }

    private boolean isSingleArticle(final ProductEnums.ProductCategory productCategory, final ProductEnums.AssortmentListType assortmentListType) {
        return ProductEnums.ProductCategory.SINGLE_ART.equals(productCategory) && (ProductEnums.AssortmentListType.C_AND_H.equals(assortmentListType) || ProductEnums.AssortmentListType.OUTLET.equals(assortmentListType));
    }

    private Product.Size setDefaultPrimarySizeValues(final Product.Size size) {

        size.setPrimarySizeDesc(LoggingConstants.STRING_NOT_DEFINED);
        size.setPrimarySizePosition(LoggingConstants.INT_NOT_DEFINED);

        return size;
    }

    private void setSecondarySize(final Product.Size size, final String secSizeRange, String secSizeIndex) {
        if (isNotBlank(secSizeRange) && isNotBlank(secSizeIndex)) {
            com.marksandspencer.extractor.domain.persistence.referencedata.Size secondarySizeRefData = referenceDataService.getSecondarySize(secSizeRange, secSizeIndex);
            if (secondarySizeRefData != null) {

                Integer position = convertToIntegerOptional(secondarySizeRefData.getPosition());
                size.setSecondarySizePosition(position);

                String description = getSizeDescriptionText(secondarySizeRefData);
                size.setSecondarySizeDesc(description);
            } else {
                logger.info("Secondary Size reference Data is not found for Range: " + secSizeRange + " and Index: " + secSizeIndex);
            }
        } else {
            logger.debug("Secondary size cannot be set because size range and/or index is missing from the message. Range: " + secSizeRange + ", Index: " + secSizeIndex);
        }
    }

    private String getSizeDescriptionText(com.marksandspencer.extractor.domain.persistence.referencedata.Size size) {

        com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription primarySizeDescRefData  = getSizeDescription(size);

        String descriptionText = primarySizeDescRefData != null ? primarySizeDescRefData.getDescription() : null;

        return isNotBlank(descriptionText) ? descriptionText : null;
    }

    private com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription getSizeDescription(final com.marksandspencer.extractor.domain.persistence.referencedata.Size sizeReference) {
        return of(sizeReference.getDescriptions()).orElse(emptyList()).stream().filter(desc -> LANGUAGE_EN.equals(desc.getLanguage())).findFirst().orElse(null);
    }

    private boolean isSizeNotAvailable(final I0016Message.Article article) {
        return StringUtils.isBlank(article.getPrimSizeRange()) &&  StringUtils.isBlank(article.getPrimarySizeIndex())  && StringUtils.isBlank(article.getSecSizeRange()) && StringUtils.isBlank(article.getSecondarySizeIndex());
    }

    private boolean isArticleToUpdate(final I0016Message.Article article, String parentArticleNo) {
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID, article.getArticleNo());
        Product existingProductInDB = productRepository.findByProductId(article.getArticleNo());
        try {
            if (ParserUtils.isCreationStatusToProcess(article, existingProductInDB) && ParserUtils.isValidArticleNumber(article) && ParserUtils.isArticleCategoryToProcess(article.getArticleCategory())) {
                return true;
            }
        } catch (InvalidStatusChangeException invalidStatusChangeException) {
            if (!parentArticlewithInvalidStatus.contains(parentArticleNo)) {

                parentArticlewithInvalidStatus.add(parentArticleNo);

                logger.warn("Product: " + parentArticleNo + " not saved due to status change from " + existingProductInDB.getStatus() + " to " + article.getCreationStatus());
            }

            logger.info(invalidStatusChangeException.getMessage());
        } catch (ValidationException validationException) {
            logger.info(validationException.getMessage());
        }
        MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
        return false;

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

    public int convertToInteger(final String number) {
        if (number != null) {
            try {
                return Integer.parseInt(number);
            } catch (NumberFormatException e) {
                return LoggingConstants.INT_NOT_DEFINED;
            }
        }
        return LoggingConstants.INT_NOT_DEFINED;
    }

    public Integer convertToIntegerOptional(final String number) {
        if (isNotBlank(number)) {
            try {
                return Integer.parseInt(number);
            } catch (NumberFormatException e) {
                logger.info("Could not parse as integer : " + number);
            }
        }
        return null;
    }

    private List<StrokeDescription> createStrokeDescriptions(final I0016Message.Article article) {
        final List<StrokeDescription> strokeDescriptions = new ArrayList<>();
        if (isNotBlank(article.getBaseUoM()) && notEmptyCollection(article.getUomList())) {
            article.getUomList().forEach(uom -> {
                if (StringUtils.equals(article.getBaseUoM(), uom.getUomName())
                        && uom.getUoMArtTextList() != null) {
                    I0016Message.UoMArtText uomArtText = uom.getUoMArtTextList()
                            .stream()
                            .filter(uomArtTxt -> uomArtTxt.getUoMArticleDesc() != null && LANGUAGE_EN.equals(uomArtTxt.getLangKeyIso()))
                            .findFirst()
                            .orElse(null);
                    if (uomArtText == null) {
                        uomArtText = uom.getUoMArtTextList()
                                .stream()
                                .filter(uomArtTxt -> uomArtTxt.getUoMArticleDesc() != null)
                                .findFirst()
                                .orElse(null);
                    }
                    if (uomArtText != null && uomArtText.getUoMArticleDesc() != null && notEmptyCollection(article.getArticleDescription())) {
                        I0016Message.UoMArtText finalUomArtText = uomArtText;
                        article.getArticleDescription().forEach(articleDescription -> {
                            StrokeDescription strokeDescription = new StrokeDescription();
                            strokeDescription.setLanguage(articleDescription.getLangKeyIso() != null ? articleDescription.getLangKeyIso() : LANGUAGE_EN);
                            strokeDescription.setDescription((String) commonUtils.requiredFieldConversion(finalUomArtText.getUoMArticleDesc(), "UoMArticleDesc"));
                            strokeDescriptions.add(strokeDescription);
                        });
                    }
                }
            });
        }
        return strokeDescriptions;
    }

    private FreshChilled createFreshChilled(final I0016Message.Article article) {
        final FreshChilled freshChilled = new FreshChilled();
        freshChilled.setTillcard(isTillCard(article.getTillCardInd()));
        if (notEmptyCollection(article.getPosList())) {
            for (I0016Message.Pos pos : article.getPosList()) {
                if (checkPosSegmentUK(pos.getSalesOrg(), pos.getDistrributionChannel())) {
                    freshChilled.setTypeCode(isTypeCode(pos.getScalesGroup()));
                    final ProductEnums.CatchweightType parsedCatchweightType = parseCatchweightType(pos.getUnitType());
                    if (parsedCatchweightType != null) {
                        freshChilled.setCatchweightType(parsedCatchweightType);
                    }
                }
            }
        }
        return freshChilled;
    }

    private ProductEnums.CatchweightType parseCatchweightType(String catchweightType) {
        if (isBlank(catchweightType)) {
            return null;
        }
        ProductEnums.CatchweightType mappedCatchweightType = ProductConstants.catchweightTypeMap.get(trimField(catchweightType));
        return mappedCatchweightType != null ? mappedCatchweightType : ProductEnums.CatchweightType.NOT_DEFINED;
    }

    private boolean isTillCard(final String tillCardInd) {
        return tillCardInd != null && (trimField(tillCardInd).equals("1") || trimField(tillCardInd).equals("2") || trimField(tillCardInd).equals("3"));
    }

    private boolean isTypeCode(final String scalesGroup) {
        return scalesGroup != null && (trimField(scalesGroup).equals("1") || trimField(scalesGroup).equals("2"));
    }

    private boolean checkPosSegmentUK(final String salesOrg, final String distrributionChannel) {
        return salesOrg != null && salesOrg.equals(ProductConstants.SALES_ORG_UK)
                && distrributionChannel != null && distrributionChannel.equals(ProductConstants.WHOLESALE_DISTRIBUTION_CHANNEL);
    }

    private LocalDate createSuspendedDate(I0016Message.Article article) {
        if (article.getSuspendedDate() != null) {
            return formatDate(article.getSuspendedDate());
        } else {
            return null;
        }
    }

    private boolean doesUomHaveDisplayOrReplenishmentPackDetails(final I0016Message.Uom uom) {
        return uom.getUomName() != null && !uom.getUomName().equalsIgnoreCase(ProductConstants.UoM_KG) && !uom.getUomName().equalsIgnoreCase(ProductConstants.UoM_EA) && !uom.getUomName().equalsIgnoreCase(ProductConstants.UoM_POR);

    }

    private boolean isCouponAccepted(final String couponAcceptInd) {
        return ProductConstants.COUPON_ACCEPTED.equals(trimField(couponAcceptInd));

    }

    private boolean isServiceWarranty(final String serviceWarranty) {
        return ProductConstants.SERVICE_WARRANTY_APPLICABLE.equals(trimField(serviceWarranty));
    }

    private List<Colour> createColour(final I0016Message.Article article) {
        String colourCode = article.getColourCode();
        List<Colour> colours = null;

        if (isNotBlank(colourCode)) {
            colours = new ArrayList<>();
            Colour colour = new Colour();
            //defaulting to MandS as per Schema
            colour.setChart(ProductEnums.ColourChart.MANDS);
            colour.setCode(colourCode);

            com.marksandspencer.extractor.domain.persistence.referencedata.Colour colourReferenceData = referenceDataService.getColour(colourCode);
            if (colourReferenceData != null) {
                if (notEmptyCollection(colourReferenceData.getDescriptions())) {
                    List<ColourDescription> colourDescriptions = colourReferenceData.getDescriptions().stream().map(this::createColourDescriptions).collect(Collectors.toList());
                    colour.setDescriptions(colourDescriptions);
                } else {
                    logger.info("Colour Descriptions Reference Data is not found for Colour Code: " + colourCode);
                }
            } else {
                logger.info("Colour Reference Data is not found for Colour Code: " + colourCode);
                final ColourDescription colourDescription = new ColourDescription();
                colourDescription.setDescription(LoggingConstants.STRING_NOT_DEFINED);
                colourDescription.setLanguage(LANGUAGE_EN);
                colour.setDescriptions(asList(colourDescription));
            }
            colours.add(colour);
        }

        return colours;
    }

    private ColourDescription createColourDescriptions(final com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription colourDescriptionReferenceData) {
        final ColourDescription colourDescription = new ColourDescription();
        colourDescription.setDescription(colourDescriptionReferenceData.getDescription() != null ? colourDescriptionReferenceData.getDescription() : LoggingConstants.STRING_NOT_DEFINED);
        colourDescription.setLanguage(colourDescriptionReferenceData.getLanguage() != null ? colourDescriptionReferenceData.getLanguage() : LANGUAGE_EN);

        return colourDescription;
    }

    private LegacySize createLegacySize(final I0016Message.Article article) {

        if (isLegacySizeNotAvailable(article)) {
            return null;
        }
        final LegacySize legacySize = new LegacySize();
        legacySize.setPrimarySizeRange((String) commonUtils.requiredFieldConversion(article.getPrimSizeRange(), "PrimSizeRange"));
        legacySize.setPrimarySizeIndex(convertToInteger(article.getPrimarySizeIndex()));
        legacySize.setSecondarySizeRange(isNotBlank(article.getSecSizeRange()) ? article.getSecSizeRange() : null);

        if (isNotBlank(article.getSecondarySizeIndex())) {
            legacySize.setSecondarySizeIndex(convertToInteger(article.getSecondarySizeIndex()));
        }
        return legacySize;
    }


    private boolean isLegacySizeNotAvailable(final I0016Message.Article article) {
        return StringUtils.isBlank(article.getPrimSizeRange()) &&  StringUtils.isBlank(article.getPrimarySizeIndex())  && StringUtils.isBlank(article.getSecSizeRange()) && StringUtils.isBlank(article.getSecondarySizeIndex());
    }

    private List<Supplier> createSuppliers(final I0016Message message, final I0016Message.Article article, ProductEnums.ProductCategory productCategory) {
        List<Supplier> suppliers;
        //Suppliers for a variant product is the union of the generic article suppliers and any variant ones.
        if (ProductEnums.ProductCategory.VARIANT_ART.equals(productCategory)) {
            List<Supplier> suppliersGenericLevel = Collections.emptyList();
            List<Supplier> suppliersVariantLevel;
            Optional<I0016Message.Article> parentArticle = getParentArticle(message);
            if (parentArticle.isPresent()) {
                suppliersGenericLevel = getSuppliersFromVendorList(parentArticle.get().getVendorList());
            }
            suppliersVariantLevel = getSuppliersFromVendorList(article.getVendorList());
            suppliers = Stream.concat(suppliersGenericLevel.stream(), suppliersVariantLevel.stream()).distinct().collect(Collectors.toList());
        } else {
            suppliers = getSuppliersFromVendorList(article.getVendorList());
        }
        return suppliers.isEmpty() ? null : suppliers;
    }

    private Optional<I0016Message.Article> getParentArticle(final I0016Message message) {
        return message.getPayload().getArticleHeader().getArticles().stream().filter(article -> isParentArticle(message.getPayload().getArticleHeader().getParentArticleNo(), article)).findFirst();
    }

    private boolean isParentArticle(String parentArticleNo, final I0016Message.Article article) {
        return parentArticleNo != null && parentArticleNo.equalsIgnoreCase(article.getArticleNo());
    }

    private List<Supplier> getSuppliersFromVendorList(final List<I0016Message.Vendor> vendorList) {
        if (vendorList == null || vendorList.isEmpty()) {
            return Collections.emptyList();
        }
        //Group vendorList by vendorID
        final Map<String, List<I0016Message.Vendor>> map = vendorList.stream()
                .filter(Objects::nonNull)
                .filter(vendor -> isNotBlank(vendor.getVendorNo()))
                .collect(Collectors.groupingBy(vendor -> vendor.getVendorNo().trim()));

        return map.isEmpty() ? Collections.emptyList() : map.values().stream().map(this::parseSupplier).collect(Collectors.toList());
    }

    private Supplier parseSupplier(final List<I0016Message.Vendor> vendorList) {
        final Supplier supplier = new Supplier();
        supplier.setSupplierID(vendorList.get(0).getVendorNo().trim());
        supplier.setFactories(vendorList.stream().map(this::parseSupplierFactory).collect(Collectors.toList()));
        return supplier;
    }

    private Supplier.Factory parseSupplierFactory(final I0016Message.Vendor vendor) {
        final Supplier.Factory factory = new Supplier.Factory();
        //if factory field is not present then setting vendor number as factory
        factory.setFactoryID(isBlank(vendor.getFactoryNo()) ? vendor.getVendorNo().trim() : vendor.getFactoryNo().trim());

        // If RegVendorFlag comes as "X" or x set as true , else set as false
        factory.setPrimaryFactory(vendor.getRegVendorFlag() != null && vendor.getRegVendorFlag().trim().equalsIgnoreCase(VALUE_X));
        return factory;
    }


    private List<Product.Pack> createPack(final I0016Message i0016Message, final I0016Message.Article article) {
        List<Product.Pack> productPacks = new ArrayList<Product.Pack>();
        for (final I0016Message.Uom uom : article.getUomList()) {
            if (doesUomHaveDisplayOrReplenishmentPackDetails(uom)) {
                Product.Pack productPack = new Product.Pack();
                productPack.setPackID(article.getArticleNo() + uom.getUomName());
                productPacks.add(productPack);
            }
        }
        return productPacks;
    }

    private Hierarchies createHierarchies(final I0016Message i0016Message, final I0016Message.Article article) {
        final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
        Hierarchies hierarchies = new Hierarchies();
        hierarchies.setProduct((String) commonUtils.requiredFieldConversion(getProduct(article), "HierarchiesProduct"));
        hierarchies.setMerchandising((String) commonUtils.requiredFieldConversion(articleHeader.getMerchandiseCat(), "HierarchiesMerchandising"));
        return hierarchies;
    }

    private ProductProperties createProductProperties(final I0016Message.Article article) {
        ProductProperties productProperties = new ProductProperties();
        productProperties.setBoxedHanging(parseTransportationGroup(article.getTransportationGroup()));
        productProperties.setCustomMade(article.getCustomMadeInd() != null && StringUtils.equalsIgnoreCase(article.getCustomMadeInd().trim(), VALUE_X));
        productProperties.setSupplyChainType(article.getSupplyChainType());
        productProperties.setHazardousMaterialNumber(formatHazardousMaterialNo(article.getHazardousMaterialNo()));
        productProperties.setHazardousMaterialDescription(getHazardousMaterialDescription(formatHazardousMaterialNo(article.getHazardousMaterialNo())));
        return productProperties;
    }

    private ProductEnums.BoxedHanging parseTransportationGroup(String transportationGroup) {
        if (isBlank(transportationGroup)) {
            return null;
        }
        final ProductEnums.BoxedHanging mappedBoxedHanging = ProductConstants.boxedHangingMap.get(trimField(transportationGroup));
        return mappedBoxedHanging != null ? mappedBoxedHanging : ProductEnums.BoxedHanging.NOT_DEFINED;
    }

    private String getProduct(final I0016Message.Article article) {
        String product = "";
        if (notEmptyCollection(article.getHierarchyLevel())) {
            for (final I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
                if ((trimField(hierarchyLevel.getHierarchyID()).equals(HIERARCHY_ID_MS)) && (trimField(hierarchyLevel.getHierarchyLevel()).equals(HIERARCHY_LEVEL))) {
                    return hierarchyLevel.getHierarchyNode();
                }
            }
        }
        return product;
    }

    private List<BillOfMaterial> createBillOfMaterials(final I0016Message.Article article) {

        List<BillOfMaterial> billOfMaterialsList = null;

        if (! CollectionUtils.isEmpty(article.getBomList())) {
            billOfMaterialsList = new ArrayList<>();
            for (final I0016Message.Bom i0016Bom : article.getBomList()) {

                if (isNotBlank(i0016Bom.getBomComponentArtNo()) && isNotBlank(i0016Bom.getComponentQty())) {
                    BillOfMaterial billOfMaterial = new BillOfMaterial();
                    billOfMaterial.setBomProductId(i0016Bom.getBomComponentArtNo());
                    billOfMaterial.setUpc(i0016Bom.getBomCompIntlArtNo());
                    billOfMaterial.setQuantity(Double.parseDouble(i0016Bom.getComponentQty()));
                    billOfMaterial.setUnitQuantity(parseComponentUom(i0016Bom.getComponentUOM()));
                    billOfMaterialsList.add(billOfMaterial);
                }
            }
        }
        return billOfMaterialsList;
    }

    private BomUnitQuantityEnum parseComponentUom(String componentUom) {

        if (isBlank(componentUom)) {
            return BomUnitQuantityEnum.EA;
        }
        final BomUnitQuantityEnum mappedBomUnitQuantity = ProductConstants.bomUnitQuantityMap.get(trimField(componentUom));
        return mappedBomUnitQuantity != null ? mappedBomUnitQuantity : BomUnitQuantityEnum.EA;

    }

    private List<ProductHierarchy> createProductHierarchies(final I0016Message.Article article) {

        List<ProductHierarchy> productHierarchies = null;
        if (notEmptyCollection(article.getHierarchyLevel())) {
            productHierarchies = new ArrayList<>();
            for (final I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
                String hierarchyId = hierarchyLevel.getHierarchyID();;
                if (isNotBlank(hierarchyId) && hierarchyId.equals(HIERARCHY_ID_MS)) {
                    ProductHierarchy productHierarchy = new ProductHierarchy();
                    productHierarchy.setNodeId((String) commonUtils.requiredFieldConversion(hierarchyLevel.getHierarchyNode(), "HierarchyNode"));
                    productHierarchy.setLevel((String) commonUtils.requiredShortFieldConversion(hierarchyLevel.getHierarchyLevel(), "HierarchyLevel"));
                    productHierarchy.setNodeDescription(hierarchyLevel.getHierarchyNodeDesc());
                    productHierarchies.add(productHierarchy);
                }
            }
        }

        //The below check is to avoid empty arraylist is returned if no Hierarchy ID found with 'MS'
        return (!(productHierarchies == null || productHierarchies.isEmpty())) ? productHierarchies : null;
    }

    private boolean isUomMatching(String baseUom, I0016Message.Uom uom) {
        return uom != null && StringUtils.isNotBlank(uom.getUomName()) && baseUom.equalsIgnoreCase(uom.getUomName());
    }

    private String fetchLegacyProductId(final I0016Message.Article article) {
        List<I0016Message.Uom> uomList = article.getUomList();
        String legacyProductId = uomList.stream()
                .filter(uom -> isUomMatching(article.getBaseUoM(), uom))
                .findFirst()
                .map(I0016Message.Uom::getMainIntlArticleNo)
                .orElse(null);
        return legacyProductId;
    }

    public double roundToDecimalScale(double value, int places) {
        return new BigDecimal(value).setScale(places, RoundingMode.HALF_UP).doubleValue();
    }

}

