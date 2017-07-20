package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.request.Grouping;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.exception.ServerException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductService;
import com.microsoft.azure.documentdb.DocumentClientException;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

	private static final String BARCODE_UPC = "barcodes.UPC";

	private final ProductRepository productRepository;

	private static final String STROKE_NUMBER = "strokeNumber";

	private static final String OUTLET_PRODUCT = "outletProduct";

	public ProductServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public Page<ProductListing> getProductsListings(final Pageable pageable) {
		final Page<Product> pageProduct = productRepository.findAll(pageable);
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

	private List<ProductListing> getProductListingByFilteredAttribute( final String attribute, final List<String> values, final String filter, final String filterValue, final String filter2, final String filterValue2) {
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
	public Product addProduct(final Product product) {
		if (this.existsByProductId(product.getProductId())) {
			throw new ProductAlreadyExistsException("The given product already exists");
		}
		save(product);
		return product;
	}

	@Override
	public Product updateProduct(final Product product) {
		if (this.existsByProductId(product.getProductId())) {
			product.setProductId(this.getProductByProductId(product.getProductId()).getProductId());
			save(product);
		} else {
			throw new NoProductFoundException("Unable to find the given Product:" + product.getProductId());
		}
		return product;
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return productRepository.findByProductId(productId) != null && StringUtils.isNotEmpty(productRepository.findByProductId(productId).getProductId());
	}

	@Override
	public void deleteByProductId(final String productId) {
		productRepository.delete(productRepository.findByProductId(productId).getProductId());
	}

	@Override
	public Product getProductByBarcodeAndStatus(final String barcode, final String status) {
		Product product;
		if (status != null) {
	  		product = productRepository.findProductByBarcodeAndStatus(barcode, status);
		} else {
	  		product = productRepository.findProductByBarcode(barcode);
		}
		if (product == null && status != null) {
			throw new NoProductFoundException("Product with barcode " + barcode + " and status " + status + " could not be found.");
		} else if (product == null) {
			throw new NoProductFoundException("Product with barcode " + barcode + " could not be found.");
		}
		return product;
	}

	@Override
	public Page<ProductListing> searchProductsByParamValueRegex(final String productIdRegex, final String productDescriptionRegex, final String barcodeRegex, final String strokeRegex, final String colourCodeRegex, final Pageable pageable) {
		final Page<Product> pageProduct = findByParamsMatchRegex(productIdRegex, productDescriptionRegex, barcodeRegex, strokeRegex, colourCodeRegex, pageable);
		return pageProduct.map(ProductListing::new);
	}

	@Override
	public GroupList getGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
		checkValidEnum(Grouping.class, grouping);
		final List<Group> groups;
		try {
			if (groupingIsNested(grouping)) {
				groups = getNestedGroupsByGroupingsWithAttributeWithOptionalFilter(STROKE_NUMBER, grouping, searchAttribute, searchValues, filter, filterValue);
			} else {
				groups = getSingleGroupsByGroupingWithAttributeWithOptionalFilter(grouping, searchAttribute, searchValues, filter, filterValue);
			}
		} catch (DocumentClientException e) {
			throw new ServerException("Sorry, there was an issue with the server. Please try again later.");
		}
		if (groups.size() == 0) {
			throw new NoProductFoundException("Unable to find products with provided attribute values");
		}
		return new GroupList(groups, grouping);
	}

	private boolean groupingIsNested(final String grouping) {
		return Grouping.colourCode.name().equals(grouping);
	}

	private List<Group> getSingleGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) throws DocumentClientException {
		return productRepository.findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(grouping, searchAttribute, searchValues, filter, filterValue);
	}

	private List<Group> getNestedGroupsByGroupingsWithAttributeWithOptionalFilter(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) throws DocumentClientException {
		return productRepository.findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue);
	}

	@Override
	public List<Product> getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(final List<String> barcodes, final String stroke, final String colourCode, final String replenishmentMethod) {
		if (!stroke.isEmpty() && !colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByFilteredAttributeIn(BARCODE_UPC, barcodes, STROKE_NUMBER, stroke, "colourCode", colourCode, OUTLET_PRODUCT, replenishmentMethod);
		} else if (!stroke.isEmpty() && !colourCode.isEmpty()) {
			return productRepository.findByBarcodeInAndStrokeNumberAndColourCode(barcodes, stroke, colourCode);
		} else if (!stroke.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByFilteredAttributeIn(BARCODE_UPC, barcodes, STROKE_NUMBER, stroke, OUTLET_PRODUCT, replenishmentMethod);
		} else if (!colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByFilteredAttributeIn(BARCODE_UPC, barcodes, "colourCode", colourCode, OUTLET_PRODUCT, replenishmentMethod);
		} else if (!stroke.isEmpty()) {
			return productRepository.findByBarcodeInAndStrokeNumber(barcodes, stroke);
		} else if (!colourCode.isEmpty()) {
			return productRepository.findByBarcodeInAndColourCode(barcodes, colourCode);
		} else if (!replenishmentMethod.isEmpty()) {
			return productRepository.findByFilteredAttributeIn(BARCODE_UPC, barcodes, OUTLET_PRODUCT, replenishmentMethod);
		} else {
			return productRepository.findByBarcodeIn(barcodes);
		}
	}

	@Override
	public List<Product> getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(final List<String> productIds, final String stroke, final String colourCode, final String replenishmentMethod) {
		if (!stroke.isEmpty() && !colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByFilteredAttributeIn("_id", productIds, STROKE_NUMBER, stroke, "colourCode", colourCode, OUTLET_PRODUCT, replenishmentMethod);
		} else if (!stroke.isEmpty() && !colourCode.isEmpty()) {
			return productRepository.findByProductIdInAndStrokeNumberAndColourCode(productIds, stroke, colourCode);
		} else if (!stroke.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByFilteredAttributeIn("_id", productIds, STROKE_NUMBER, stroke, OUTLET_PRODUCT, replenishmentMethod);
		}  else if (!colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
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
	 * Adapter method to the repository #findByParamsMatchRegex(...) method to handle null parameter values to mach the requirements. The repository method fails on null regex values while we want it to be interpreted as
	 * an 'all' wildcard. Replacing null values with empty string ensures this.
	 * ideally this transformation should be in the repository layer but this trade-off was made to keep the architecture simple, using the spring data interface directly instead of
	 * introducing a proxy class.
	 */
	private Page<Product> findByParamsMatchRegex(final String productIdRegex, final String productDescriptionRegex, final String barcodeRegex, final String strokeRegex, final String colourCodeRegex, final Pageable pageable) {
		return productRepository.findByParamsMatchRegex(nullAsRegexAllChar(productIdRegex), nullAsRegexAllChar(productDescriptionRegex), nullAsRegexAllChar(barcodeRegex), nullAsRegexAllChar(strokeRegex), nullAsRegexAllChar(colourCodeRegex), pageable);
	}

	/**
	 * Check that the provided enum value is a valid value of the enum with the provided name.
	 * @throws ValidationException if the provided enum value is invalid.
	 */
	private static void checkValidEnum(final Class enumName, final String enumValue) {
		if (!EnumUtils.isValidEnum(enumName, enumValue)) {
			throw new ValidationException(enumValue + " is not supported.");
		}
	}

    private static String nullAsRegexAllChar(final String parameter) {
		return parameter != null ? parameter : ".*";
	}

	private void save(final Product Product) {
		productRepository.save(Product);
	}

}
