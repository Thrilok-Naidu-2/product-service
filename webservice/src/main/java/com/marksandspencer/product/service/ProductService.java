package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIdsList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

	Page<ProductListing> getProductsListings(final Pageable pageable);

	Product getProductByProductId(final String productId);

	//List<Product> getProductByProductId(final List<String> productIds);

	List<Product> getProductByAttribute(final String attribute, final List<String> values);

	Page<ProductListing> getProductListingByAttribute(final Pageable pageable, final String attribute, final List<String> values);

	Page<ProductListing> getProductListingByAttributeWithOptionalFilter(final Pageable pageable, final String attribute, final List<String> values, final String filter, final String filterValue);

	GroupedProductIdsList getProductIdsWithAttributeInGroupsWithStrokeFilter(final String group, final String searchAttribute, final List<String> searchValues, final String strokeNumber);

	GroupedProductIdsList getProductIdsWithAttributeInSingleGroupsWithStrokeFilter(final String group, final String searchAttribute, final List<String> searchValues, final String strokeNumber);

	GroupedProductIdsList getProductIdsWithAttributeInNestedGroupsWithStrokeFilter(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String strokeNumber);

	Product addProduct(final Product product);

	Product updateProduct(final Product product);

	boolean existsByProductId(final String productId);

	void deleteByProductId(final String productId);

	Product getProductByBarcodeAndStatus(final String barcode, final String status);

	Page<ProductListing> searchProductsByParamValueRegex(final String productIdRegex, final String productDescriptionRegex, final String barcodeRegex, final String strokeRegex, final String colourCodeRegex, final Pageable pageable);

	/**
	 * Get a list of products from the barcodes and optional stroke and/or colourCode filter.
	 *
	 * @param barcodes
	 * 		required list of barcodes to search for
	 * @param stroke
	 * 		optional filter by strokenumber
	 * @param colourCode
	 * 		optional filter by colourCode
	 * @return list of products that match the requirements
	 */
	List<Product> getProductsByBarcodesFilterStrokeColourCode(final List<String> barcodes, final String stroke, final String colourCode);

}
