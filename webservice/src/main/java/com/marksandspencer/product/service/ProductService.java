package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    Page<ProductListing> getProductsListings(final Pageable pageable, final String updatedFromDate, String updatedToDate, String assortmentListType);

    Product getProductByProductId(final String productId);

    ProductWithBom getBomByProductId(final String productId);

    Page<ProductListing> getProductsByBomId(final Pageable pageable, final String bomId);

    //List<Product> getProductByProductId(final List<String> productIds);

    List<Product> getProductByAttribute(final String attribute, final List<String> values);

    Page<ProductListing> getProductListingByAttribute(final Pageable pageable, final String attribute, final List<String> values);

    Page<ProductListing> getProductListingByAttributeWithOptionalFilter(final Pageable pageable, final String attribute, final List<String> values, final String filter, final String filterValue, final String filter2, final String filterValue2);

    List<ProductListing> getProductListingByAttributeWithOptionalFilter(final String attribute, final List<String> values, final String filter, final String filterValue, final String filter2, final String filterValue2);

    GroupList getGroupsByGroupingWithAttributeWithOptionalFilter(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2);

    boolean existsByProductId(final String productId);

    String getAssortmentListTypeValue(String assortmentType);

    void deleteByProductId(final String productId);

    Product getProductByBarcodeAndStatusAndType(final String barcode, final String status, final String barcodeType);

    Page<ProductListing> searchProductsByParamValueRegex(final String productId, final String productDescription, final String barcode, final String barcodeType, final String stroke, final String colourCode, final String assortmentListType, final String status, final String updatedFromDate,
                                                         final String updatedToDate, final Pageable pageable);


    /**
     * Get a list of products from the barcodes and optional stroke and/or colourCode filter.
     *
     * @param barcodes
     *         required list of barcodes to search for
     * @param stroke
     *         optional filter by strokenumber
     * @param colourCode
     *         optional filter by colourCode
     * @return list of products that match the requirements
     */
    List<Product> getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(final List<String> barcodes, final String stroke, final String colourCode, final String replenishmentMethod, final String barcodeType);

    /**
     * Get a list of products from the productIds and optional stroke and/or colourCode filter.
     *
     * @param productIds
     *         required list of productIds to search for
     * @param stroke
     *         optional filter by strokenumber
     * @param colourCode
     *         optional filter by colourCode
     *     @param replenishmentMethod
     *         optional filter by replenishmentMethod (outletProduct)
     *
     * @return list of products that match the requirements
     */
    List<Product> getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(final List<String> productIds, final String stroke, final String colourCode, final String replenishmentMethod);



}
