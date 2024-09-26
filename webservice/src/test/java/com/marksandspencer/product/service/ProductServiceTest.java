package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductEnums;
import com.marksandspencer.product.domain.ProductGroups;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.StoreDisplaySales;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.enums.HazardousMaterialDescriptionEnum;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.helper.DateTimeExtractUtils;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.number.OrderingComparison.greaterThanOrEqualTo;
import static org.hamcrest.number.OrderingComparison.lessThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@MockitoSettings(strictness = Strictness.LENIENT)
@ActiveProfiles("dev")
public class ProductServiceTest {

    private static final String PRODUCT_ID = "1234";

    private static final String PRODUCT_ID_2 = "5678";

    private static final String BOM_ID = "000000000020001245";

    private static final String HIERARCHY_LEVEL_8_1 = "G8-T0441V";

    private static final String HIERARCHY_LEVEL_8_2 = "G8-T1440V";

    private static final ProductEnums.ProductType PRODUCT_TYPE = ProductEnums.ProductType.FASHION;

    private static final String PRODUCT_DESCRIPTION = "Flared trousers";

    private static final String VERSION = "version";

    private static final String ACTIVE = "01";

    private static final String BARCODES = "barcodes.";

    private static final String BARCODETYPE1 = "upc";

    private static final String BARCODETYPE_SHORTCODE = "shortCode";

    private static final String INVALIDBARCODETYPE = "abcde";

    private static final String BARCODE = "999999";

    private static final String BARCODE_2 = "999999";

    private static final String STROKE = "100";

    private static final String STROKE_2 = "2245";

    private static final String STROKE_NUMBER = "strokeNumber";

    private static final String COLOUR_CODE_VALUE = "Y0";

    private static final String COLOUR_CODE = "colourCode";

    private static final String PRODUCT_ID_REGEX = "dummyRegex1";

    private static final String PRODUCT_DESCRIPTION_REGEX = "dummyRegex2";

    private static final String BARCODE_REGEX = "dummyRegex3";

    private static final String BARCODETYPE_REGEX = "upc";

    private static final String STROKE_REGEX = "dummyRegex4";

    private static final String COLOUR_CODE_REGEX = "dummyRegex5";

    private static final String ASSORTMENT_LIST_TYPE_REGEX = "dummyRegex6";

    private static final String STATUS_REGEX = "dummyRegex7";

    private static final ProductEnums.ProductCategory PRODUCT_CATEGORY = ProductEnums.ProductCategory.SINGLE_ART;

    private static final String ATTRIBUTE_STROKE = "strokeNumber";

    private static final String SHELF_LIFE = "0";

    private static final ProductEnums.PeriodIndicatorEnum PERIOD_IND = ProductEnums.PeriodIndicatorEnum.M;

    private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

    private static final String ATTRIBUTE_HIERARCHY_LEVEL_8 = "hierarchyLevel8";

    private static final String ATTRIBUTE_REPLENISHMENT_METHOD = "outletProduct";

    private static final String ATTRIBUTE_REPLENISHMENT_METHOD_VALUE = "N";

    private static final String ATTRIBUTE_COLOUR_CODE = "colourCode";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final long PAGE_TOTAL_ELEMENTS = 2L;

    private static final String PARAMETER_GROUPING = "grouping";

    private static final String PARAMETER_GROUPING_TOP = "topGrouping";

    private static final String PARAMETER_GROUPING_NESTED = "nestedGrouping";

    private static final String PARAMETER_SEARCH_ATTRIBUTE = "searchAttribute";

    private static final String PARAMETER_SEARCH_VALUES = "searchValues";

    private static final String PARAMETER_FILTER_ATTRIBUTE = "filterAttribute";

    private static final String PARAMETER_FILTER_VALUE = "filterValue";

    private static final String SUMMER = "Summer";

    private static final String NOT_FOUND = " could not be found.";

    private static final String PRODUCT_WITH_ID = "Product with barcode ";

    private final PageRequest defaultPageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);

    private final Page<Product> defaultPageProductsList = new PageImpl<>(ProductFactory.getPageProductsList().getContent(), defaultPageRequest, PAGE_TOTAL_ELEMENTS);

    private final List<String> productIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private final List<String> hierarchyLevel8Values = Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2);

    private final List<String> strokeNumbers = Arrays.asList(STROKE, STROKE_2);

    private final List<String> barcodes =  Arrays.asList(BARCODE, BARCODE_2);

    private final List<String> barcodes1 =  Arrays.asList("06478638", "06478638");

    private final Product defaultProduct = ProductFactory.getProduct();

    private final ProductWithBom defaultProductBom = ProductFactory.getProductBom();

    @Mock
    private ProductRepository productRepository;

    private final HashMap<String, Object> parameters = new HashMap<>();

    private final HashMap<String, Object> expected = new HashMap<>();

    private ProductService productService;

    private static final String COUNTRY_GB = "GB";

    private static final String COUNTRY_BE = "BE";

    private static final String COUNTRY_IE = "IE";

    private static final String COUNTRY_FR = "FR";

    private static final String CATEGORY_MWST = "MWST";

    private static final String ONE = "1";

    private static final String CATEGORY_JTX1 = "JTX1";

    private static final LocalDate SUSPENDED_DATE = LocalDate.of(2016, Month.SEPTEMBER, 27);


    private static final String LAST_UPDATED_SOURCE_ISO_DATE = "2018-01-01T18:05:22.000Z";

    private static final String UPDATED_FROM_ISO_DATE = "2018-01-01";

    private static final String UPDATED_TO_ISO_DATE = "2018-01-02";

    private static final String ASSORTMENT_LIST_TYPE = "Outlet";

    private static final String UPDATED_FROM_ISO_DATE_INVALID = "INVALID";

    private static final String UPDATED_TO_ISO_DATE_INVALID = "INVALID";

    private static final String ASSORTMENT_LIST_TYPE_INVALID = "INVALID";

    private static final LocalDate REPSTART_DATE = LocalDate.of(2014, Month.SEPTEMBER, 27);

    private static final LocalDate REPEND_DATE = LocalDate.of(2099, Month.SEPTEMBER, 27);

    private static final LocalDate REPSTART_DATE1 = LocalDate.of(2013, Month.SEPTEMBER, 27);

    private static final String HAZARDOUS_MATERIAL_NO = "3164";

    private static final HazardousMaterialDescriptionEnum HAZARDOUS_MATERIAL_DESCRIPTION = HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE;

    @BeforeEach
    public void setup() {
        productService = new ProductServiceImpl(productRepository);
    }

    @Test
    public void shouldGetProductListingWhenUpdatedFromDateIsNull() {
        defaultProduct.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProduct.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(defaultProduct));
        when(productRepository.listProductsByLastUpdatedSourceAndAssortmentListType(
                Optional.empty(),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductListing> listing = productService.getProductsListings(defaultPageRequest, null, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
        assertThat(listing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));
    }

    @Test
    public void shouldThrowValidationExceptionForGetProductListingInvalidUpdatedFromDate() {
        Throwable exception = assertThrows(ValidationException.class, () -> {
            productService.getProductsListings(defaultPageRequest, UPDATED_FROM_ISO_DATE_INVALID, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);
        });
        assertEquals(UPDATED_FROM_ISO_DATE_INVALID + " is an unsupported Date/DateTime Format. Only following ISO Formats are supported [yyyy-MM-dd, yyyy-MM-dd'T'HH:mm:ss.SSSZ].", exception.getMessage());
    }

    @Test
    public void shouldGetProductListingWhenUpdatedToDateIsNull() {
        defaultProduct.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProduct.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(defaultProduct));
        when(productRepository.listProductsByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)),
                Optional.empty(),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductListing> listing = productService.getProductsListings(defaultPageRequest, UPDATED_FROM_ISO_DATE, null, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
        assertThat(listing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)));
    }

    @Test
    public void shouldThrowValidationExceptionForGetProductListingInvalidUpdatedToDate() {
        Throwable exception = assertThrows(ValidationException.class, () -> {
            productService.getProductsListings(defaultPageRequest, UPDATED_FROM_ISO_DATE, UPDATED_TO_ISO_DATE_INVALID, ASSORTMENT_LIST_TYPE);
        });
        assertEquals(UPDATED_TO_ISO_DATE_INVALID + " is an unsupported Date/DateTime Format. Only following ISO Formats are supported [yyyy-MM-dd, yyyy-MM-dd'T'HH:mm:ss.SSSZ].", exception.getMessage());
    }


    @Test
    public void shouldGetProductListingWhenAssortmentListTypeIsNull() {
        defaultProduct.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(defaultProduct));
        when(productRepository.listProductsByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.empty(),
                defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductListing> listing = productService.getProductsListings(defaultPageRequest, UPDATED_FROM_ISO_DATE, UPDATED_TO_ISO_DATE, null);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
        assertThat(listing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));
    }

    @Test
    public void shouldGetProductListingWhenAllOptionalParametersAreNull() {
        final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(defaultProduct));
        when(productRepository.findAll(defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductListing> listing = productService.getProductsListings(defaultPageRequest, null, null, null);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
        assertThat(listing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
    }

    @Test
    public void shouldGetProductListingWhenAllOptionalParametersAreProvided() {
        defaultProduct.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProduct.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(defaultProduct));
        when(productRepository.listProductsByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductListing> listing = productService.getProductsListings(defaultPageRequest, UPDATED_FROM_ISO_DATE, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
        assertThat(listing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));
    }

    @Test
    public void shouldGetProductListingWhenDateTimeIsProvidedInLastUpdatedDate() {

        defaultProduct.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProduct.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(defaultProduct));
        when(productRepository.listProductsByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE)),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest))
                .thenReturn(pageProduct);

        final Page<ProductListing> listing = productService.getProductsListings(defaultPageRequest, LAST_UPDATED_SOURCE_ISO_DATE, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
        assertThat(listing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE)));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));

    }

    @Test
    public void shouldReturnEnumValueOutlet() {
        final String value = productService.getAssortmentListTypeValue("OU");
        assertEquals("Outlet", value);
    }

    @Test
    public void shouldReturnEnumValueClothingAndHome() {
        final String value = productService.getAssortmentListTypeValue("C_AND");
        assertEquals("ClothingAndHome", value);
    }

    @Test
    public void shouldReturnEnumValueFoods() {
        final String value = productService.getAssortmentListTypeValue("FOODS");
        assertEquals("Foods", value);
    }

    @Test
    public void shouldGetProductByProductId() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        final Product product = productService.getProductByProductId(PRODUCT_ID);

        assertNotNull(product);
        assertThat(product.getProductId(), is(PRODUCT_ID));
        assertThat(product.getProductType(), is(PRODUCT_TYPE));
        assertThat(product.getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(product.getProductCategory(), is(PRODUCT_CATEGORY));
        assertThat(product.getSeason().getSeason(), is(SUMMER));
        assertThat(product.getSeason().getYear(), is("2017"));
        assertThat(product.isBarcodeIndicator(), is(true));
        assertThat(product.getProductLife().getPeriodIndicator(), is(PERIOD_IND));
        assertThat(product.getProductLife().getTotalShelfLife(), is(SHELF_LIFE));
        assertNull(product.isEcomExclusive());
        assertThat(product.getBaseTradeItemFormat(), is(ProductEnums.BaseTradeItemFormat.EA));
        assertThat(product.getGroups().getOrder(), is(ProductGroups.OrderType.NORMAL));
        assertThat(product.getTax().get(0).getCountry(), is(COUNTRY_GB));
        assertThat(product.getTax().get(0).getOutputTax().get(0).getCategory(), is(CATEGORY_MWST));
        assertThat(product.getTax().get(0).getOutputTax().get(2).getCategory(), is(CATEGORY_JTX1));
        assertThat(product.getTax().get(0).getOutputTax().get(0).getClassification(), is(ONE));
        assertThat(product.getStrokeDesc().get(0).getLanguage(), is("EN"));
        assertThat(product.getStrokeDesc().get(0).getDescription(), is("PANA PTX60 H/THEA"));
        assertThat(product.getStoreDisplaySales().getDisplayMethod(), is(StoreDisplaySales.DisplayMethod.UNIT));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(0).getCountry(), is(COUNTRY_BE));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(1).getCountry(), is(COUNTRY_GB));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(2).getCountry(), is(COUNTRY_IE));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(3).getCountry(), is(COUNTRY_FR));
        assertThat(product.getFreshChilled().getCatchweightType(), is(ProductEnums.CatchweightType.CATCHWEIGHT));
        assertThat(product.getFreshChilled().isTillcard(), is(true));
        assertThat(product.getFreshChilled().isTypeCode(), is(false));
        assertThat(product.getSuspendedDate(), is(SUSPENDED_DATE));
        assertThat(product.getCustoms().getCommodityCode(), is("1904101000"));
        assertThat(product.getLegacySize().getPrimarySizeRange(), is("P2"));
        assertThat(String.valueOf(product.getLegacySize().getPrimarySizeIndex()), is("3"));
        assertThat(product.getLegacySize().getSecondarySizeRange(), is("S2"));
        assertThat(String.valueOf(product.getLegacySize().getSecondarySizeIndex()), is("4"));
        assertThat(product.getColours().get(0).getChart(), is(ProductEnums.ColourChart.MANDS));
        assertThat(product.getColours().get(0).getCode(), is("Y0"));
        assertThat(product.getColours().get(0).getDescriptions().get(0).getDescription(), is("BLACK"));
        assertThat(product.getColours().get(0).getDescriptions().get(0).getLanguage(), is("EN"));
        assertThat(product.getVersion().get(0).getUnitNetWeight(), is(55));
        assertThat(product.getVersion().get(0).getDrainedWeight(), is(33));
        assertThat(product.getVersion().get(0).getRepStartDate(), is(REPSTART_DATE));
        assertThat(product.getVersion().get(0).getRepEndDate(), is(REPEND_DATE));
    }

    @Test
    public void shouldGetActiveForOrderingStartAndEndDate() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        final Product product = productService.getProductByProductId(PRODUCT_ID);
        assertEquals(product.getDemandPlanning().get(0).getActiveForOrderingStart(), LocalDate.now());
        assertEquals(product.getDemandPlanning().get(0).getActiveForOrderingEnd(), LocalDate.of(9999, Month.DECEMBER, 27));
    }

    @Test
    public void shouldGetProductByProductIdWithMultipleVersion() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        final Product product = productService.getProductByProductId(PRODUCT_ID);
        product.setVersion(ProductFactory.getMultipleVersion());

        assertNotNull(product);
        assertThat(product.getProductId(), is(PRODUCT_ID));
        assertThat(product.getProductType(), is(PRODUCT_TYPE));
        assertThat(product.getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(product.getProductCategory(), is(PRODUCT_CATEGORY));
        assertThat(product.getSeason().getSeason(), is(SUMMER));
        assertThat(product.getSeason().getYear(), is("2017"));
        assertThat(product.isBarcodeIndicator(), is(true));
        assertThat(product.getProductLife().getPeriodIndicator(), is(PERIOD_IND));
        assertThat(product.getProductLife().getTotalShelfLife(), is(SHELF_LIFE));
        assertNull(product.isEcomExclusive());
        assertThat(product.getBaseTradeItemFormat(), is(ProductEnums.BaseTradeItemFormat.EA));
        assertThat(product.getGroups().getOrder(), is(ProductGroups.OrderType.NORMAL));
        assertThat(product.getTax().get(0).getCountry(), is(COUNTRY_GB));
        assertThat(product.getTax().get(0).getOutputTax().get(0).getCategory(), is(CATEGORY_MWST));
        assertThat(product.getTax().get(0).getOutputTax().get(2).getCategory(), is(CATEGORY_JTX1));
        assertThat(product.getTax().get(0).getOutputTax().get(0).getClassification(), is(ONE));
        assertThat(product.getStrokeDesc().get(0).getLanguage(), is("EN"));
        assertThat(product.getStrokeDesc().get(0).getDescription(), is("PANA PTX60 H/THEA"));
        assertThat(product.getStoreDisplaySales().getDisplayMethod(), is(StoreDisplaySales.DisplayMethod.UNIT));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(0).getCountry(), is(COUNTRY_BE));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(1).getCountry(), is(COUNTRY_GB));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(2).getCountry(), is(COUNTRY_IE));
        assertThat(product.getProductRestrictions().getAgeRestriction().get(3).getCountry(), is(COUNTRY_FR));
        assertThat(product.getFreshChilled().getCatchweightType(), is(ProductEnums.CatchweightType.CATCHWEIGHT));
        assertThat(product.getFreshChilled().isTillcard(), is(true));
        assertThat(product.getFreshChilled().isTypeCode(), is(false));
        assertThat(product.getSuspendedDate(), is(SUSPENDED_DATE));
        assertThat(product.getCustoms().getCommodityCode(), is("1904101000"));
        assertThat(product.getLegacySize().getPrimarySizeRange(), is("P2"));
        assertThat(String.valueOf(product.getLegacySize().getPrimarySizeIndex()), is("3"));
        assertThat(product.getLegacySize().getSecondarySizeRange(), is("S2"));
        assertThat(String.valueOf(product.getLegacySize().getSecondarySizeIndex()), is("4"));
        assertThat(product.getColours().get(0).getChart(), is(ProductEnums.ColourChart.MANDS));
        assertThat(product.getColours().get(0).getCode(), is("Y0"));
        assertThat(product.getColours().get(0).getDescriptions().get(0).getDescription(), is("BLACK"));
        assertThat(product.getColours().get(0).getDescriptions().get(0).getLanguage(), is("EN"));
        assertThat(product.getVersion().get(0).getVersion(), is(0));
        assertThat(product.getVersion().get(0).getUnitNetWeight(), is(55));
        assertThat(product.getVersion().get(0).getDrainedWeight(), is(33));
        assertThat(product.getVersion().get(0).getRepStartDate(), is(REPSTART_DATE));
        assertThat(product.getVersion().get(0).getRepEndDate(), is(REPEND_DATE));
        assertThat(product.getVersion().get(1).getVersion(), is(20130927));
        assertThat(product.getVersion().get(1).getUnitNetWeight(), is(57));
        assertThat(product.getVersion().get(1).getDrainedWeight(), is(37));
        assertThat(product.getVersion().get(1).getRepStartDate(), is(REPSTART_DATE1));
        assertThat(product.getVersion().get(1).getRepEndDate(), is(REPEND_DATE));

    }

    @Test
    public void shouldGetProductByProductIdWithSupplyChainType() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);
        final Product product = productService.getProductByProductId(PRODUCT_ID);
        assertEquals("F02", product.getProperties().getSupplyChainType());
    }

    @Test
    public void shouldThrowNoProductFoundException() {
        final String id = ProductFactory.getProduct().getProductId();
        when(productRepository.findByProductId(id)).thenReturn(null);
        Throwable exception = assertThrows(NoProductFoundException.class, () -> {
            productService.getProductByProductId(id);
        });
        assertEquals("Product with id " + id + NOT_FOUND, exception.getMessage());
    }


    @Test
    public void shouldDeleteProductByProductId() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        productService.deleteByProductId(PRODUCT_ID);

        verify(productRepository, atLeastOnce()).deleteById(PRODUCT_ID);
    }

    @Test
    public void shouldCheckIfProductExistsByProductId_IsTrue() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        final boolean exists = productService.existsByProductId(PRODUCT_ID);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfProductExistsByProductId_IsFalse() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(null);

        final boolean exists = productService.existsByProductId(PRODUCT_ID);

        assertThat(exists, is(false));
    }

    @Test
    public void shouldGetProductListingForParameterValuesRegex() {
        when(productRepository.findByParamsMatchRegex(PRODUCT_ID_REGEX, PRODUCT_DESCRIPTION_REGEX, BARCODE_REGEX, BARCODETYPE_SHORTCODE, STROKE_REGEX, COLOUR_CODE_REGEX, ASSORTMENT_LIST_TYPE_REGEX, STATUS_REGEX,
                DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE), DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE), defaultPageRequest)).thenReturn(defaultPageProductsList);

        final Page<ProductListing> listing = productService.searchProductsByParamValueRegex(PRODUCT_ID_REGEX, PRODUCT_DESCRIPTION_REGEX, BARCODE_REGEX, BARCODETYPE_SHORTCODE, STROKE_REGEX, COLOUR_CODE_REGEX, ASSORTMENT_LIST_TYPE_REGEX, STATUS_REGEX,
                UPDATED_FROM_ISO_DATE, UPDATED_TO_ISO_DATE, defaultPageRequest);

        assertPagedListingSimilarToPagedList(listing, defaultPageProductsList);
    }

    @Test
    public void shouldGetProductByProductIdList() {
        when(productRepository.findByAttributeIn("productId", productIds)).thenReturn(ProductFactory.getProductsList());

        final List<Product> listing = productService.getProductByAttribute("productId", productIds);

        assertTrue(listing.size() == 2);
    }

    @Test
    public void shouldGetProductByItemIdList() {
        when(productRepository.findByAttributeIn(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values)).thenReturn(defaultPageProductsList);

        final Page<ProductListing> listing = productService.getProductListingByAttribute(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values);

        assertPagedListingSimilarToPagedList(listing, defaultPageProductsList);
    }


    @Test
    public void shouldGetProductByItemIdListAndStroke() {
        when(productRepository.findByFilteredAttributeIn(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values, ATTRIBUTE_STROKE, STROKE)).thenReturn(defaultPageProductsList);

        final Page<ProductListing> listing = productService.getProductListingByAttributeWithOptionalFilter(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values, ATTRIBUTE_STROKE, STROKE, ATTRIBUTE_REPLENISHMENT_METHOD, "");

        assertPagedListingSimilarToPagedList(listing, defaultPageProductsList);
    }

    @Test
    public void shouldGetProductByBarcodeAndStatus() {
        when(productRepository.findProductByBarcodeAndStatus(VERSION, BARCODE, ACTIVE)).thenReturn(defaultProduct);

        productService.getProductByBarcodeAndStatusAndType(BARCODE, ACTIVE, "");
        verify(productRepository, times(1)).findProductByBarcodeAndStatus(VERSION, BARCODE, ACTIVE);
    }

    @Test
    public void shouldGetProductByBarcode() {
        when(productRepository.findProductByBarcode(BARCODE)).thenReturn(defaultProduct);

        productService.getProductByBarcodeAndStatusAndType(BARCODE, "", "");
        verify(productRepository, times(1)).findProductByBarcode(BARCODE);
    }

    @Test
    public void shouldGetProductByBarcodeStatusAndBarcodeType() {
        when(productRepository.findProductByBarcodeAndStatusAndType(VERSION, BARCODES + BARCODETYPE1, BARCODE, ACTIVE)).thenReturn(defaultProduct);

        productService.getProductByBarcodeAndStatusAndType(BARCODE, ACTIVE, BARCODETYPE1);
        verify(productRepository, times(1)).findProductByBarcodeAndStatusAndType(VERSION, BARCODES + BARCODETYPE1, BARCODE, ACTIVE);
    }

    @Test
    public void shouldGetProductByBarcodeStatusAndBarcodeAnyTypeNotUpc() {
        when(productRepository.findProductByBarcodeAndStatusAndType(VERSION, BARCODES + BARCODETYPE_SHORTCODE, BARCODE, ACTIVE)).thenReturn(defaultProduct);

        productService.getProductByBarcodeAndStatusAndType(BARCODE, ACTIVE, BARCODETYPE_SHORTCODE);
        verify(productRepository, times(1)).findProductByBarcodeAndStatusAndType(VERSION, BARCODES + BARCODETYPE_SHORTCODE, BARCODE, ACTIVE);
    }

    @Test
    public void shouldGetProductByBarcodeAndBarcodeType() {
        when(productRepository.findProductByBarcodeAndType(VERSION, BARCODES + BARCODETYPE1, BARCODE)).thenReturn(defaultProduct);

        productService.getProductByBarcodeAndStatusAndType(BARCODE, "", BARCODETYPE1);
        verify(productRepository, times(1)).findProductByBarcodeAndType(VERSION, BARCODES + BARCODETYPE1, BARCODE);
    }

    @Test
    public void shouldThrowNoProductFoundExceptionForBarcodeAndStatus() {
        final Product product = ProductFactory.getProduct();
        final String barcode = product.getBarcodes().getUpc();
        final String status = product.getStatus();

        when(productRepository.findProductByBarcodeAndStatus(VERSION, BARCODE, ACTIVE)).thenReturn(null);
        Throwable exception = assertThrows(NoProductFoundException.class, () -> {
            productService.getProductByBarcodeAndStatusAndType(barcode, status, null);
        });
        assertEquals("Product with barcode " + barcode + " and status " + status + NOT_FOUND, exception.getMessage());

    }

    @Test
    public void shouldThrowNoProductFoundExceptionForBarcodeAndStatusAndBarcodeType() {
        final Product product = ProductFactory.getProduct();
        final String barcode = product.getBarcodes().getShortCode();
        final String status = product.getStatus();

        when(productRepository.findProductByBarcodeAndStatusAndType(VERSION, BARCODES + BARCODETYPE_SHORTCODE, BARCODE, ACTIVE)).thenReturn(null);
        Throwable exception = assertThrows(NoProductFoundException.class, () -> {
            productService.getProductByBarcodeAndStatusAndType(barcode, status, BARCODETYPE1);
        });
        assertEquals("Product with barcode " + barcode + " and status " + status + NOT_FOUND, exception.getMessage());

    }

    @Test
    public void shouldThrowNoProductFoundExceptionForInvalidBarcodeType() {
        final Product product = ProductFactory.getProduct();
        final String barcode = product.getBarcodes().getShortCode();

        when(productRepository.findProductByBarcodeAndType(VERSION, BARCODES + INVALIDBARCODETYPE, BARCODE)).thenReturn(defaultProduct);
        Throwable exception = assertThrows(NoProductFoundException.class, () -> {
            productService.getProductByBarcodeAndStatusAndType(barcode, null, INVALIDBARCODETYPE);
        });
        assertEquals("Invalid barcodeType. No Product found with the entered barcodeType " + INVALIDBARCODETYPE, exception.getMessage());
    }

    @Test
    public void shouldThrowNoProductFoundExceptionForBarcodeAndBarcodeType() {
        final Product product = ProductFactory.getProduct();
        //final String barcode = product.getBarcodes().getUpc();
        final String barcode = product.getBarcodes().getShortCode();

        when(productRepository.findProductByBarcodeAndType(VERSION, BARCODES + BARCODETYPE_SHORTCODE, BARCODE)).thenReturn(null);
        Throwable exception = assertThrows(NoProductFoundException.class, () -> {
            productService.getProductByBarcodeAndStatusAndType(barcode, "", BARCODETYPE_SHORTCODE);
        });
    }

    @Test
    public void shouldGetProductsByBarcodeList() {
        when(productRepository.findByBarcodeIn(VERSION, BARCODES + BARCODETYPE1, barcodes1)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes1, "", "", "", null);
        verify(productRepository, times(1)).findByBarcodeIn(anyString(), anyString(), anyList());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndAllFilters() {
        when(productRepository.findByAll(VERSION, BARCODES + BARCODETYPE_SHORTCODE, barcodes, STROKE_NUMBER, STROKE, COLOUR_CODE, COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODETYPE_SHORTCODE);

        verify(productRepository, times(1)).findByAll(anyString(), anyString(), anyList(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndAllFitersExceptRepenishment() {
        when(productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + BARCODETYPE1, barcodes1, STROKE_NUMBER, STROKE, COLOUR_CODE, COLOUR_CODE_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes1, STROKE, COLOUR_CODE_VALUE, "", BARCODETYPE1);

        verify(productRepository, times(1)).findByBarcodeAndFilteredAttributeIn(anyString(), anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndAllFitersExceptColourCode() {
        when(productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + BARCODETYPE1, barcodes1, STROKE_NUMBER, STROKE, ATTRIBUTE_REPLENISHMENT_METHOD, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes1, STROKE, "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODETYPE1);

        verify(productRepository, times(1)).findByBarcodeAndFilteredAttributeIn(anyString(), anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndAllFitersExceptStrokeNumber() {
        when(productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + BARCODETYPE1, barcodes1, COLOUR_CODE, COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes1, "", COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODETYPE1);

        verify(productRepository, times(1)).findByBarcodeAndFilteredAttributeIn(anyString(), anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndAllFitersExceptBarcodeType() {
        when(productRepository.findByBarcodeStrokeColourCodeAndRM(VERSION, barcodes1, STROKE_NUMBER, STROKE, COLOUR_CODE, COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes1, STROKE, COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, null);

        verify(productRepository, times(1)).findByBarcodeStrokeColourCodeAndRM(anyString(), anyList(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndColourCodeAndBarcodeType() {
        when(productRepository.findByBarcodeInAndColourCodeAndBarcodeType(VERSION, BARCODES + BARCODETYPE_SHORTCODE, barcodes, COLOUR_CODE_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", COLOUR_CODE_VALUE, "", BARCODETYPE_SHORTCODE);

        verify(productRepository, times(1)).findByBarcodeInAndColourCodeAndBarcodeType(anyString(), anyString(), anyList(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndStrokeAndBarcodeType() {
        when(productRepository.findByBarcodeInAndStrokeNumberAndBarcodeType(VERSION, BARCODES + BARCODETYPE_SHORTCODE, barcodes, STROKE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, "", "", BARCODETYPE_SHORTCODE);

        verify(productRepository, times(1)).findByBarcodeInAndStrokeNumberAndBarcodeType(anyString(), anyString(), anyList(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndReplenishmentMethodAndBarcodeType() {
        when(productRepository.findByBarcodeInBarcodeTypeAndReplenishmentMethod(VERSION, BARCODES + BARCODETYPE_SHORTCODE, barcodes, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODETYPE_SHORTCODE);

        verify(productRepository, times(1)).findByBarcodeInBarcodeTypeAndReplenishmentMethod(anyString(), anyString(), anyList(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndStrokeAndColourCode() {
        when(productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, STROKE_NUMBER, STROKE, COLOUR_CODE, COLOUR_CODE_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, COLOUR_CODE_VALUE, "", null);

        verify(productRepository, times(1)).findByBarcodeInAndTwoFilters(anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndStrokeAndReplenishment() {
        when(productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, STROKE_NUMBER, STROKE, ATTRIBUTE_REPLENISHMENT_METHOD, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, null);

        verify(productRepository, times(1)).findByBarcodeInAndTwoFilters(anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndColourCodeAndReplenishment() {
        when(productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, COLOUR_CODE, COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", COLOUR_CODE_VALUE, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, null);

        verify(productRepository, times(1)).findByBarcodeInAndTwoFilters(anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndColourCode() {
        when(productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, COLOUR_CODE, COLOUR_CODE_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", COLOUR_CODE_VALUE, "", null);

        verify(productRepository, times(1)).findByBarcodeInAndOneFilter(anyString(), anyList(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndStroke() {
        when(productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, STROKE_NUMBER, STROKE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, "", "", null);

        verify(productRepository, times(1)).findByBarcodeInAndOneFilter(anyString(), anyList(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndReplenishment() {
        when(productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, ATTRIBUTE_REPLENISHMENT_METHOD, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, null);

        verify(productRepository, times(1)).findByBarcodeInAndOneFilter(anyString(), anyList(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAndBarcodeType() {
        when(productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + BARCODETYPE_SHORTCODE, barcodes)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", "", "", BARCODETYPE_SHORTCODE);

        verify(productRepository, times(1)).findByBarcodeAndFilteredAttributeIn(anyString(), anyString(), anyList());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByBarcodeListAlone() {
        when(productRepository.findByBarcodeIn(VERSION, BARCODES + BARCODETYPE1, barcodes)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", "", "", null);

        verify(productRepository, times(1)).findByBarcodeIn(anyString(), anyString(), anyList());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldThrowInvalidBarcodeExceptionByBarcodeListAndStrokeAndInvalidBarcodeType() {
        final List<Product> products = ProductFactory.getProductsList();
        when(productRepository.findByBarcodeInAndStrokeNumberAndBarcodeType(VERSION, BARCODES + INVALIDBARCODETYPE, barcodes, STROKE)).thenReturn(products);

        Throwable exception = assertThrows(NoProductFoundException.class, () -> {
            productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, "", "",  INVALIDBARCODETYPE);
        });
        assertEquals("Invalid barcodeType. No Product found with the entered barcodeType " + INVALIDBARCODETYPE, exception.getMessage());
    }

    @Test
    public void shouldGetGroupsGroupedByStrokeNumberForPostedHierarchyLevel8ValuesForJson() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE);
        withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_HIERARCHY_LEVEL_8);
        withParameter(PARAMETER_SEARCH_VALUES, hierarchyLevel8Values);
        withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_STROKE);
        withParameter(PARAMETER_FILTER_VALUE, "");

        expect(PARAMETER_GROUPING, ATTRIBUTE_STROKE);

        assertGroupsByGroupingWithOptionalFilterMatchGroups();
    }

    @Test
    public void shouldGetGroupsGroupedByParentProductIdFilteredByStrokeNumberForPostedHierarchyLevel8ValuesForJson() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_HIERARCHY_LEVEL_8);
        withParameter(PARAMETER_SEARCH_VALUES, hierarchyLevel8Values);
        withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_STROKE);
        withParameter(PARAMETER_FILTER_VALUE, STROKE);

        expect(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);

        assertGroupsByGroupingWithOptionalFilterMatchGroups();
    }

    @Test
    public void shouldGetGroupsGroupedByParentProductIdFilteredByColourCodeForPostedStrokeNumbersForJson() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_STROKE);
        withParameter(PARAMETER_SEARCH_VALUES, strokeNumbers);
        withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_COLOUR_CODE);
        withParameter(PARAMETER_FILTER_VALUE, COLOUR_CODE);

        expect(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);

        assertGroupsByGroupingWithOptionalFilterMatchGroups();
    }

    @Test
    public void shouldGetGroupsGroupedByColourCodeAndStrokeNumberFilteredByStrokeNumberForPostedHierarchyLevel8ValuesForJson() {
        withParameter(PARAMETER_GROUPING_TOP, ATTRIBUTE_STROKE);
        withParameter(PARAMETER_GROUPING_NESTED, ATTRIBUTE_COLOUR_CODE);
        withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_HIERARCHY_LEVEL_8);
        withParameter(PARAMETER_SEARCH_VALUES, hierarchyLevel8Values);
        withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_STROKE);
        withParameter(PARAMETER_FILTER_VALUE, STROKE);

        expect(PARAMETER_GROUPING_NESTED, ATTRIBUTE_COLOUR_CODE);

        assertNestedGroupsByGroupingsWithOptionalFilterMatchGroups();
    }

    private void withParameter(final String name, final Object value) {
        parameters.put(name, value);
    }

    private void expect(final String name, final Object value) {
        expected.put(name, value);
    }

    private void assertGroupsMatchesListOfGroups(final GroupList actualGroups, final List<Group> expectedGroups) {
        final List<Group> actualGroupList = actualGroups.getGroups();
        final int actualGroupsSize = actualGroupList.size();
        assertThat(actualGroupsSize, is(expectedGroups.size()));
        for (int item = 0; item < actualGroupsSize; item++) {
            assertThat(actualGroupList.get(item), is(expectedGroups.get(item)));
        }
    }

    @Test
    public void shouldGetProductsByProductIdList() {
        when(productRepository.findByProductIdIn(productIds)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, "", "", "");

        verify(productRepository, times(1)).findByProductIdIn(anyList());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByProductIdListAndStroke() {
        when(productRepository.findByProductIdInAndStrokeNumber(productIds, STROKE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, STROKE, "", "");

        verify(productRepository, times(1)).findByProductIdInAndStrokeNumber(anyList(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByProductIdListAndColourCode() {
        when(productRepository.findByProductIdInAndColourCode(productIds, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, "", COLOUR_CODE, "");

        verify(productRepository, times(1)).findByProductIdInAndColourCode(anyList(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetProductsByProductIdListAndStrokeAndColourCode() {
        when(productRepository.findByProductIdInAndStrokeNumberAndColourCode(productIds, STROKE, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());
        final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, STROKE, COLOUR_CODE, "");

        verify(productRepository, times(1)).findByProductIdInAndStrokeNumberAndColourCode(anyList(), anyString(), anyString());
        assertTrue(products.size() == 2);
    }

    @Test
    public void shouldGetBomByProductId() {
        when(productRepository.findBomByProductId(PRODUCT_ID)).thenReturn(defaultProductBom);

        final ProductWithBom productWithBom = productService.getBomByProductId(PRODUCT_ID);

        assertNotNull(productWithBom);
        assertThat(productWithBom.getProductId(), is(PRODUCT_ID));
        assertTrue(productWithBom.getBoms().size() == 2);

    }

    @Test
    public void shouldGetBomProductUpcByProductId() {
        when(productRepository.findBomByProductId(PRODUCT_ID)).thenReturn(defaultProductBom);

        final ProductWithBom productWithBom = productService.getBomByProductId(PRODUCT_ID);

        assertEquals("0012345", productWithBom.getBoms().get(0).getUpc());

    }

    @Test
    public void shouldGetProductsByBomId() {
        final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(ProductFactory.getProduct()));
        when(productRepository.findByBomId(defaultPageRequest, BOM_ID)).thenReturn(pageProduct);
        final Page<ProductListing> productListing = productService.getProductsByBomId(defaultPageRequest, BOM_ID);
        assertThat(productListing.getTotalElements(), is(1L));
        assertThat(productListing.getTotalPages(), is(1));
        assertThat(productListing.getNumberOfElements(), is(1));
        assertThat(productListing.getContent().size(), is(1));
        assertThat(productListing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(productListing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
        assertThat(productListing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
    }

    @Test
    public void shouldGetEmptyContentForInvalidBomId() {
        final Page<Product> pageProduct = new PageImpl<>(new ArrayList<>());
        when(productRepository.findByBomId(defaultPageRequest, BOM_ID)).thenReturn(pageProduct);
        final Page<ProductListing> pagedListing = productService.getProductsByBomId(defaultPageRequest, BOM_ID);
        assertThat(pagedListing.getTotalElements(), is(0L));
        assertThat(pagedListing.getContent().isEmpty(), is(true));
    }

    @Test
    public void shouldGetHazardousMaterialNoByProductId() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        final Product product = productService.getProductByProductId(PRODUCT_ID);
        assertThat(product.getProperties().getHazardousMaterialNumber(), is(HAZARDOUS_MATERIAL_NO));
        assertThat(product.getProperties().getHazardousMaterialDescription(), is(HAZARDOUS_MATERIAL_DESCRIPTION));
    }

    @SuppressWarnings("unchecked")
    private void assertGroupsByGroupingWithOptionalFilterMatchGroups() {
        final String grouping = (String) parameters.get(PARAMETER_GROUPING);
        final String searchAttribute = (String) parameters.get(PARAMETER_SEARCH_ATTRIBUTE);
        final List<String> searchValues = (List<String>) parameters.get(PARAMETER_SEARCH_VALUES);
        final String filterAttribute = (String) parameters.get(PARAMETER_FILTER_ATTRIBUTE);
        final String filterValue = (String) parameters.get(PARAMETER_FILTER_VALUE);

        final List<Group> groups = ProductFactory.getGroups();
        when(productRepository.findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(grouping, searchAttribute, searchValues, filterAttribute, filterValue, "", ""))
                .thenReturn(groups);

        final GroupList groupList = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, "", searchAttribute, searchValues, filterAttribute, filterValue, "", "");

        verify(productRepository, times(1)).findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(anyString(), anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertThat(groupList.getGroupName(), is(expected.get(PARAMETER_GROUPING)));
        assertGroupsMatchesListOfGroups(groupList, groups);
    }

    @SuppressWarnings("unchecked")
    private void assertNestedGroupsByGroupingsWithOptionalFilterMatchGroups() {
        final String topGrouping = (String) parameters.get(PARAMETER_GROUPING_TOP);
        final String nestedGrouping = (String) parameters.get(PARAMETER_GROUPING_NESTED);
        final String searchAttribute = (String) parameters.get(PARAMETER_SEARCH_ATTRIBUTE);
        final List<String> searchValues = (List<String>) parameters.get(PARAMETER_SEARCH_VALUES);
        final String filterAttribute = (String) parameters.get(PARAMETER_FILTER_ATTRIBUTE);
        final String filterValue = (String) parameters.get(PARAMETER_FILTER_VALUE);

        final List<Group> nestedGroups = ProductFactory.getNestedGroups();
        when(productRepository.findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(topGrouping, nestedGrouping, searchAttribute, searchValues, filterAttribute, filterValue, "", ""))
                .thenReturn(nestedGroups);

        final GroupList groupList = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(nestedGrouping, "", searchAttribute, searchValues, filterAttribute, filterValue, "", "");

        verify(productRepository, times(1)).findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(anyString(), anyString(), anyString(), anyList(), anyString(), anyString(), anyString(), anyString());
        assertThat(groupList.getGroupName(), is(expected.get(PARAMETER_GROUPING_NESTED)));
        assertGroupsMatchesListOfGroups(groupList, nestedGroups);
    }

    private void assertPagedListingSimilarToPagedList(final Page<ProductListing> pagedListing, final Page<Product> pagedProductsList) {
        assertThat(pagedListing.getNumber(), is(pagedProductsList.getNumber()));
        assertThat(pagedListing.getSize(), is(pagedProductsList.getSize()));
        assertThat(pagedListing.getTotalElements(), is(pagedProductsList.getTotalElements()));

        assertThat(pagedListing.getContent().size(), is(pagedProductsList.getContent().size()));

        final int size = pagedListing.getContent().size();
        for (int item = 0; item  < size; item++) {
            assertThat(pagedListing.getContent().get(item).getProductId(), is(pagedProductsList.getContent().get(item).getProductId()));
            assertThat(pagedListing.getContent().get(item).getProductType(), is(pagedProductsList.getContent().get(item).getProductType()));
            assertThat(pagedListing.getContent().get(item).getProductDescriptions(), is(pagedProductsList.getContent().get(item).getProductDescriptions()));
            assertThat(pagedListing.getContent().get(item).getBarcodes(), is(pagedProductsList.getContent().get(item).getBarcodes()));
            assertThat(pagedListing.getContent().get(item).getStrokeNumber(), is(pagedProductsList.getContent().get(item).getStrokeNumber()));
            assertThat(pagedListing.getContent().get(item).getColourCode(), is(pagedProductsList.getContent().get(item).getColourCode()));
        }
    }

}
