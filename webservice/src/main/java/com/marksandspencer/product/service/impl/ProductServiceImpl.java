package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductEnums;
import com.marksandspencer.product.domain.ProductEnums.Barcodes;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.request.Grouping;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.helper.DateTimeExtractUtils;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductService;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Service
public class ProductServiceImpl implements ProductService {

    private static final String BARCODE_UPC = "barcodes.upc";

    private static final String VERSION = "version";

    private static final String BARCODES = "barcodes.";

    private final ProductRepository productRepository;

    private static final String STROKE_NUMBER = "strokeNumber";

    private static final String OUTLET_PRODUCT = "outletProduct";

    private static final String COLOUR_CODE = "colourCode";

    private static final String PUNCTUATIONS = ".*";

    private static final String INVALIDBARCODETYPE_MESSAGE = "Invalid barcodeType. No Product found with the entered barcodeType ";

    public ProductServiceImpl(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Page<ProductListing> getProductsListings(final Pageable pageable, final String updatedFromDate, String updatedToDate, String assortmentListType) {
        Page<Product> pageProduct;
        if (isNotEmpty(updatedFromDate) || isNotEmpty(updatedToDate) || isNotEmpty(assortmentListType)) {
            String assortmentListTypeValue = getAssortmentListTypeValue(assortmentListType);

            final Optional<Instant> updatedFrom = Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(updatedFromDate));
            final Optional<Instant> updatedTo = Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(updatedToDate));
            final Optional<String> assortmentListTypeOptional = isNotEmpty(assortmentListTypeValue) ? Optional.of(assortmentListTypeValue) : Optional.empty();

            pageProduct = productRepository.listProductsByLastUpdatedSourceAndAssortmentListType(updatedFrom, updatedTo, assortmentListTypeOptional, pageable);
        } else {
            pageProduct = productRepository.findAll(pageable);
        }
        return pageProduct.map(ProductListing::new);
    }

    @Override
    public Product getProductByProductId(final String productId) {
        final Product product = productRepository.findByProductId(productId);
        if (product == null) {
            throw new NoProductFoundException("Product with id " + productId + " could not be found.");
        }
        return product;
    }

    @Override
    public ProductWithBom getBomByProductId(final String productId) {
        final ProductWithBom product = productRepository.findBomByProductId(productId);
        if (product == null) {
            throw new NoProductFoundException("Product with id " + productId + " could not be found.");
        }
        return product;
    }

    @Override
    public Page<ProductListing> getProductsByBomId(final Pageable pageable, final String bomId) {
        final Page<Product> productList = productRepository.findByBomId(pageable, bomId);
        return productList.map(ProductListing::new);
    }

    public List<Product> getProductByAttribute(final String attribute, final List<String> values) {
        return productRepository.findByAttributeIn(attribute, values);
    }

    public Page<ProductListing> getProductListingByAttribute(final Pageable pageable, final String attribute, final List<String> values) {
        final Page<Product> pageProduct = productRepository.findByAttributeIn(pageable, attribute, values);
        return pageProduct.map(ProductListing::new);
    }

    private List<ProductListing> getProductListingByAttribute(final String attribute, final List<String> values) {
        final List<Product> pageProduct = productRepository.findByAttributeIn(attribute, values);
        List<ProductListing> list = new ArrayList<>();
        pageProduct.forEach(product -> list.add(new ProductListing(product)));
        return list;
    }

    private Page<ProductListing> getProductListingByFilteredAttribute(final Pageable pageable, final String attribute, final List<String> values, final String filter, final String filterValue) {
        final Page<Product> pageProduct = productRepository.findByFilteredAttributeIn(pageable, attribute, values, filter, filterValue);
        return pageProduct.map(ProductListing::new);
    }

    private Page<ProductListing> getProductListingByFilteredAttribute(final Pageable pageable, final String attribute, final List<String> values, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        final Page<Product> pageProduct = productRepository.findByFilteredAttributeIn(pageable, attribute, values, filter, filterValue, filter2, filterValue2);
        return pageProduct.map(ProductListing::new);
    }

    private List<ProductListing> getProductListingByFilteredAttribute(final String attribute, final List<String> values, final String filter, final String filterValue) {
        final List<Product> pageProduct = productRepository.findByFilteredAttributeIn(attribute, values, filter, filterValue);
        List<ProductListing> list = new ArrayList<>();
        pageProduct.forEach(product -> list.add(new ProductListing(product)));
        return list;
    }

    private List<ProductListing> getProductListingByFilteredAttribute(final String attribute, final List<String> values, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        final List<Product> pageProduct = productRepository.findByFilteredAttributeIn(attribute, values, filter, filterValue, filter2, filterValue2);
        List<ProductListing> list = new ArrayList<>();
        pageProduct.forEach(product -> list.add(new ProductListing(product)));
        return list;
    }

    @Override
    public Page<ProductListing> getProductListingByAttributeWithOptionalFilter(final Pageable pageable, final String attribute, final List<String> values, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        if (filterValue.isEmpty() && filterValue2.isEmpty()) {
            return getProductListingByAttribute(pageable, attribute, values);
        } else if (filterValue2.isEmpty()) {
            return getProductListingByFilteredAttribute(pageable, attribute, values, filter, filterValue);
        } else if (filterValue.isEmpty()) {
            return getProductListingByFilteredAttribute(pageable, attribute, values, filter2, filterValue2);
        } else {
            return getProductListingByFilteredAttribute(pageable, attribute, values, filter, filterValue, filter2, filterValue2);
        }
    }

    @Override
    public List<ProductListing> getProductListingByAttributeWithOptionalFilter(final String attribute, final List<String> values, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        if (filterValue.isEmpty() && filterValue2.isEmpty()) {
            return getProductListingByAttribute(attribute, values);
        } else if (filterValue2.isEmpty()) {
            return getProductListingByFilteredAttribute(attribute, values, filter, filterValue);
        } else if (filterValue.isEmpty()) {
            return getProductListingByFilteredAttribute(attribute, values, filter2, filterValue2);
        } else {
            return getProductListingByFilteredAttribute(attribute, values, filter, filterValue, filter2, filterValue2);
        }
    }


    @Override
    public boolean existsByProductId(final String productId) {
        return productRepository.findByProductId(productId) != null && StringUtils.isNotEmpty(productRepository.findByProductId(productId).getProductId());
    }

    @Override
    public void deleteByProductId(final String productId) {
        productRepository.deleteById(productRepository.findByProductId(productId).getProductId());
    }

    @Override
    public Product getProductByBarcodeAndStatusAndType(final String barcode, final String status, final String barcodeType) {
        Product product = new Product();

        if (!checkBarCodeTypeNullOrInvalid(barcodeType)) {
            product = getProductWithBarcodeType(barcode, status, barcodeType, product);
        } else {
            product = getProductWithoutBarcodeType(barcode, status);
        }

        if (product == null && !status.isEmpty()) {
            throw new NoProductFoundException("Product with barcode " + barcode + " and status " + status + " could not be found.");
        } else if (product == null) {
            throw new NoProductFoundException("Product with barcode " + barcode + " could not be found.");
        }
        return product;
    }

    private boolean checkBarCodeTypeNullOrInvalid(String barcodeType) {
        boolean isnull;
        try {
            if (barcodeType == null || barcodeType.contentEquals("")) {
                isnull = true;
            }  else {
                Barcodes.valueOf(barcodeType);
                isnull = false;
            }
        } catch (IllegalArgumentException e) {
            throw new NoProductFoundException(INVALIDBARCODETYPE_MESSAGE + barcodeType);
        } catch (NullPointerException e) {
            isnull = true;
        }
        return isnull;
    }

    private Product getProductWithoutBarcodeType(String barcode, String status) {
        Product product;
        if (!status.isEmpty()) {
            product = productRepository.findProductByBarcodeAndStatus(VERSION, barcode, status);
        }  else {
            product = productRepository.findProductByBarcode(barcode);
        }
        return product;
    }

    private Product getProductWithBarcodeType(String barcode, String status, String barcodeType, Product product) {
        if (barcodeType != null) {
            if (!status.isEmpty()) {
                product = productRepository.findProductByBarcodeAndStatusAndType(VERSION, BARCODES + barcodeType, barcode, status);
            } else {
                product = productRepository.findProductByBarcodeAndType(VERSION, BARCODES + barcodeType, barcode);
            }
        }
        return product;
    }

    @Override
    public Page<ProductListing> searchProductsByParamValueRegex(final String productId, final String productDescription, final String barcode, final String barcodeType, final String stroke, final String colourCode, final String assortmentListType, final String status,
                                                                final String updatedFromDate, final String updatedToDate, final Pageable pageable) {
        final Instant updatedFrom = DateTimeExtractUtils.getInstantFromParsedDate(updatedFromDate);
        final Instant updatedTo = DateTimeExtractUtils.getInstantFromParsedDate(updatedToDate);

        String assortmentListTypeValue = getAssortmentListTypeValue(assortmentListType);

        final Page<Product> pageProduct = productRepository
                .findByParamsMatchRegex(productId, productDescription, barcode, barcodeType, stroke, colourCode, assortmentListTypeValue, status, updatedFrom, updatedTo, pageable);

        return pageProduct.map(ProductListing::new);
    }

    public String getAssortmentListTypeValue(String assortmentType) {
        if (isEmpty(assortmentType)) {
            return null;
        } else if (ProductEnums.AssortmentListType.C_AND_H.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return ProductEnums.AssortmentListType.C_AND_H.value();
        } else if (ProductEnums.AssortmentListType.OUTLET.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return ProductEnums.AssortmentListType.OUTLET.value();
        } else if (ProductEnums.AssortmentListType.FOODS.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return ProductEnums.AssortmentListType.FOODS.value();
        } else if (ProductEnums.AssortmentListType.NOT_DEFINED.name().matches(PUNCTUATIONS + assortmentType.toUpperCase() + PUNCTUATIONS)) {
            return ProductEnums.AssortmentListType.NOT_DEFINED.value();
        } else {
            return assortmentType;
        }
    }

    @Override
    public GroupList getGroupsByGroupingWithAttributeWithOptionalFilter(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        checkValidEnum(Grouping.class, topGroup);
        final List<Group> groups;
        String groupType;
        if (groupingIsNested(topGroup)) {
            groups = getNestedGroupsByGroupingsWithAttributeWithOptionalFilter(STROKE_NUMBER, topGroup, searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
            groupType = topGroup;
        } else if (topGroup.equalsIgnoreCase(Grouping.strokeNumber.toString()) && nestedGroup.equalsIgnoreCase(Grouping.colourCode.toString())) {
            groups = getNestedGroupsByGroupingsWithAttributeWithOptionalFilter(topGroup, nestedGroup, searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
            groupType = nestedGroup;
        } else {
            groups = getSingleGroupsByGroupingWithAttributeWithOptionalFilter(topGroup, searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
            groupType = topGroup;
        }
        if (groups.isEmpty()) {
            throw new NoProductFoundException("Unable to find products with provided attribute values");
        }
        return new GroupList(groups, groupType);
    }

    private boolean groupingIsNested(final String grouping) {
        return Grouping.colourCode.name().equals(grouping);
    }

    private List<Group> getSingleGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        return productRepository.findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(grouping, searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
    }

    private List<Group> getNestedGroupsByGroupingsWithAttributeWithOptionalFilter(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        return productRepository.findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
    }

    @Override
    public List<Product> getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(final List<String> barcodes, final String stroke, final String colourCode, final String replenishmentMethod, final String barcodeType) {

        List<Product> productList = new ArrayList<>();
        if (!checkBarCodeTypeNullOrInvalid(barcodeType)) {
            productList = getProductsWithBarcodeTypeNotNull(barcodes, stroke, colourCode, replenishmentMethod, barcodeType, productList);
        } else {
            productList = getProductsWhenBarcodeTypeNull(barcodes, stroke, colourCode, replenishmentMethod);
        }
        if (productList.isEmpty()) {
            throw new NoProductFoundException("No products with barcodes " + barcodes + " and provided filters are found.");
        }
        return productList;
    }

    private List<Product> getProductsWhenBarcodeTypeNull(List<String> barcodes, String stroke, String colourCode, String replenishmentMethod) {
        List<Product> productList;
        if (!stroke.isEmpty() && !colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
            productList = productRepository.findByBarcodeStrokeColourCodeAndRM(VERSION, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
        } else if (!stroke.isEmpty() && !colourCode.isEmpty()) {
            productList = productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode);
        } else if (!stroke.isEmpty() && !replenishmentMethod.isEmpty()) {
            productList = productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, STROKE_NUMBER, stroke, OUTLET_PRODUCT, replenishmentMethod);
        } else if (!colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
            productList = productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
        } else if (!stroke.isEmpty()) {
            productList = productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, STROKE_NUMBER, stroke);
        } else if (!colourCode.isEmpty()) {
            productList = productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, COLOUR_CODE, colourCode);
        } else if (!replenishmentMethod.isEmpty()) {
            productList = productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, OUTLET_PRODUCT, replenishmentMethod);
        } else {
            productList = productRepository.findByBarcodeIn(VERSION, BARCODE_UPC, barcodes);
        }
        return productList;
    }

    private List<Product> getProductsWithBarcodeTypeNotNull(List<String> barcodes, String stroke, String colourCode, String replenishmentMethod, String barcodeType, List<Product> productList) {
        if (barcodeType != null) {
            if (!stroke.isEmpty() && !colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
                productList = productRepository.findByAll(VERSION, BARCODES + barcodeType, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
            }  else if (!stroke.isEmpty() && !colourCode.isEmpty()) {
                productList = productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode);
            } else if (!stroke.isEmpty() && !replenishmentMethod.isEmpty()) {
                productList = productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes, STROKE_NUMBER, stroke, OUTLET_PRODUCT, replenishmentMethod);
            } else if (!colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
                productList = productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
            } else if (!stroke.isEmpty()) {
                productList = productRepository.findByBarcodeInAndStrokeNumberAndBarcodeType(VERSION, BARCODES + barcodeType, barcodes, stroke);
            } else if (!colourCode.isEmpty()) {
                productList = productRepository.findByBarcodeInAndColourCodeAndBarcodeType(VERSION, BARCODES + barcodeType, barcodes, colourCode);
            } else if (!replenishmentMethod.isEmpty()) {
                productList = productRepository.findByBarcodeInBarcodeTypeAndReplenishmentMethod(VERSION, BARCODES + barcodeType, barcodes, replenishmentMethod);
            } else {
                productList = productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes);
            }
        }
        return productList;
    }


    @Override
    public List<Product> getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(final List<String> productIds, final String stroke, final String colourCode, final String replenishmentMethod) {
        if (!stroke.isEmpty() && !colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
            return productRepository.findByFilteredAttributeIn("_id", productIds, STROKE_NUMBER, stroke, "colourCode", colourCode, OUTLET_PRODUCT, replenishmentMethod);
        } else if (!stroke.isEmpty() && !colourCode.isEmpty()) {
            return productRepository.findByProductIdInAndStrokeNumberAndColourCode(productIds, stroke, colourCode);
        } else if (!stroke.isEmpty() && !replenishmentMethod.isEmpty()) {
            return productRepository.findByFilteredAttributeIn("_id", productIds, STROKE_NUMBER, stroke, OUTLET_PRODUCT, replenishmentMethod);
        } else if (!colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
            return productRepository.findByFilteredAttributeIn("_id", productIds, "colourCode", colourCode, OUTLET_PRODUCT, replenishmentMethod);
        } else if (!stroke.isEmpty()) {
            return productRepository.findByProductIdInAndStrokeNumber(productIds, stroke);
        } else if (!colourCode.isEmpty()) {
            return productRepository.findByProductIdInAndColourCode(productIds, colourCode);
        } else if (!replenishmentMethod.isEmpty()) {
            return productRepository.findByFilteredAttributeIn("_id", productIds, OUTLET_PRODUCT, replenishmentMethod);
        } else {
            return productRepository.findByProductIdIn(productIds);
        }
    }

    /**
     * Check that the provided enum value is a valid value of the enum with the provided name.
     *
     * @throws ValidationException
     *         if the provided enum value is invalid.
     */
    private static void checkValidEnum(final Class enumName, final String enumValue) {
        if (!EnumUtils.isValidEnum(enumName, enumValue)) {
            throw new ValidationException(enumValue + " is not supported.");
        }
    }

}
