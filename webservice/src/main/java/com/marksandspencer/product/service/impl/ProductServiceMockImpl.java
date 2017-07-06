package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceMockImpl implements ProductService {

	@Override
	public Page<ProductListing> getProductsListings(final Pageable pageable) {
		return ProductFactory.getProductList();
	}

//	@Override
//	public List<Product> getProductByProductId(final List<String> productIds) {
//		return ProductFactory.getProductsList();
//	}

	@Override
	public List<Product> getProductByAttribute(final String attribute, final List<String> ids) {
		return ProductFactory.getProductsList();
	}

	@Override
	public Page<ProductListing> getProductListingByAttribute(final Pageable pageable, final String attribute, final List<String> ids) {
		return ProductFactory.getProductList();
	}

	@Override
	public Page<ProductListing> getProductListingByAttributeWithOptionalFilter(final Pageable pageable, final String attribute, final List<String> ids, final String filter, final String filterValue, final String filter2, final String filterValue2) {
		return ProductFactory.getProductList();
	}

	@Override
	public List<ProductListing> getProductListingByAttributeWithOptionalFilter(final String attribute, final List<String> ids, final String filter, final String filterValue, final String filter2, final String filterValue2) {
		return ProductFactory.getProductListNoPage();
	}

	public Product getProductByProductId(final String productId) {
		return ProductFactory.getProduct();
	}

	@Override
	public GroupList getGroupsByGroupingWithAttributeWithOptionalFilter(final String group, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
		return ProductFactory.getGroupList();
	}

	@Override
	public Product addProduct(final Product product) {
		return ProductFactory.getProduct();
	}

	@Override
	public Product updateProduct(final Product product) {
		return ProductFactory.getProduct();
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return true;
	}

	@Override
	public void deleteByProductId(final String productId) {
	}

	@Override
    public Product getProductByBarcodeAndStatus(final String barcode, final String status) {
		return ProductFactory.getProduct();
	}

	@Override
	public Page<ProductListing> searchProductsByParamValueRegex(final String productIdRegex, final String productDescriptionRegex, final String barcodeRegex, final String strokeRegex, final String colourCodeRegex, final Pageable pageable) {
		return null;
	}

	@Override
	public List<Product> getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(final List<String> barcodes, final String stroke, final String colourCode, final String replenishmentMethod) {
		return ProductFactory.getProductsList();
	}

	@Override
	public List<Product> getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(final List<String> productIds, final String stroke, final String colourCode, final String replenishmentMethod) {
		return ProductFactory.getProductsList();
	}

}
