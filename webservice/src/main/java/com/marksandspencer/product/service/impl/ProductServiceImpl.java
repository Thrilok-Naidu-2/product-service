package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductEnums;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductEnums.Barcodes;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.request.Grouping;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductService;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

@Service
public class ProductServiceImpl implements ProductService {

	private static final String BARCODE_UPC = "barcodes.upc";

	private static final String VERSION = "version";

	private static final String BARCODES = "barcodes.";

	private static final String UPC = "upc";

	private final ProductRepository productRepository;

	private static final String STROKE_NUMBER = "strokeNumber";

	private static final String OUTLET_PRODUCT = "outletProduct";

	private static final String COLOUR_CODE = "colourCode";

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

	@Override
	public ProductWithBom getBomByProductId(final String productId) {
		final ProductWithBom product = productRepository.findBomByProductId(productId);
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
		productRepository.delete(productRepository.findByProductId(productId).getProductId());
	}

	@Override
	public Product getProductByBarcodeAndStatus(final String barcode, final String status, final String barcodeType) {
		Product product;
		Barcodes[] enumValues = Barcodes.values();
		Barcodes enumValue = Arrays.stream(enumValues).filter(barcodeTypeEnumValue -> barcodeTypeEnumValue.toString().equals(barcodeType)).findAny().orElse(null);
		if ( enumValue == null && barcodeType != null && status != null ) {
			throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
		} else if (enumValue == null && barcodeType != null ) {
			throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
		} else if (enumValue != null && barcodeType != null && status !=  null ) {
			product = productRepository.findProductByBarcodeAndStatusAndType(VERSION, BARCODES + barcodeType, barcode, status);
		} else if (enumValue != null && barcodeType != null) {
			product = productRepository.findProductByBarcodeAndType(VERSION , BARCODES + barcodeType, barcode );
		} else if (status != null) {
			product = productRepository.findProductByBarcodeAndStatus(VERSION, barcode, status);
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
	public Page<ProductListing> searchProductsByParamValueRegex(final String productIdRegex, final String productDescriptionRegex, final String barcodeRegex, final String barcodeTypeRegex, final String strokeRegex, final String colourCodeRegex,
																final String assortmentListTypeRegex, final String statusRegex,
																final Pageable pageable) {
		final Page<Product> pageProduct = productRepository.findByParamsMatchRegex(productIdRegex, productDescriptionRegex, barcodeRegex,barcodeTypeRegex, strokeRegex, colourCodeRegex, assortmentListTypeRegex, statusRegex, pageable);

		return pageProduct.map(ProductListing::new);
	}

	@Override
	public GroupList getGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
		checkValidEnum(Grouping.class, grouping);
		final List<Group> groups;
		if (groupingIsNested(grouping)) {
			groups = getNestedGroupsByGroupingsWithAttributeWithOptionalFilter(STROKE_NUMBER, grouping, searchAttribute, searchValues, filter, filterValue);
		} else {
			groups = getSingleGroupsByGroupingWithAttributeWithOptionalFilter(grouping, searchAttribute, searchValues, filter, filterValue);
		}
		if (groups.size() == 0) {
			throw new NoProductFoundException("Unable to find products with provided attribute values");
		}
		return new GroupList(groups, grouping);
	}

	private boolean groupingIsNested(final String grouping) {
		return Grouping.colourCode.name().equals(grouping);
	}

	private List<Group> getSingleGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
		return productRepository.findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(grouping, searchAttribute, searchValues, filter, filterValue);
	}

	private List<Group> getNestedGroupsByGroupingsWithAttributeWithOptionalFilter(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
		return productRepository.findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue);
	}

	@Override
	public List<Product> getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(final List<String> barcodes, final String stroke, final String colourCode, final String replenishmentMethod, final String barcodeType) {
		Product product;
		Barcodes[] enumValues = Barcodes.values();
		Barcodes enumValue = Arrays.stream(enumValues).filter(barcodeTypeEnumValue -> barcodeTypeEnumValue.toString().equals(barcodeType)).findAny().orElse(null);
		System.out.println("barcodeType......." + barcodeType);
		if (!stroke.isEmpty() && !colourCode.isEmpty() && !replenishmentMethod.isEmpty() && !barcodeType.isEmpty()) {
			if(enumValue != null) {
				return productRepository.findByAll(VERSION, BARCODES + barcodeType, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		}  else if (!stroke.isEmpty() && !colourCode.isEmpty() && !barcodeType.isEmpty()) {
			if(enumValue != null) {
				return productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		} else if (!stroke.isEmpty() && !replenishmentMethod.isEmpty() && !barcodeType.isEmpty()) {
			if (enumValue != null) {
				return productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes, STROKE_NUMBER, stroke, OUTLET_PRODUCT, replenishmentMethod);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		} else if (!colourCode.isEmpty() && !replenishmentMethod.isEmpty() && !barcodeType.isEmpty()) {
			if (enumValue != null) {
				return productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		} else if (!stroke.isEmpty() && !colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByBarcodeStrokeColourCodeAndRM(VERSION, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
		} else if (!stroke.isEmpty() && !barcodeType.isEmpty()) {
			if (enumValue != null) {
				return productRepository.findByBarcodeInAndStrokeNumberAndBarcodeType(VERSION, BARCODES + barcodeType, barcodes, stroke);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		} else if (!colourCode.isEmpty() && !barcodeType.isEmpty()) {
			if (enumValue != null) {
				return productRepository.findByBarcodeInAndColourCodeAndBarcodeType(VERSION, BARCODES + barcodeType, barcodes, colourCode);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		} else if (!barcodeType.isEmpty() && !replenishmentMethod.isEmpty()) {
			if (enumValue != null) {
				return productRepository.findByBarcodeInBarcodeTypeAndReplenishmentMethod(VERSION, BARCODES + barcodeType, barcodes, replenishmentMethod);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		} else if (!stroke.isEmpty() && !colourCode.isEmpty()) {
			return productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, STROKE_NUMBER, stroke, COLOUR_CODE, colourCode);
		} else if (!stroke.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, STROKE_NUMBER, stroke, OUTLET_PRODUCT, replenishmentMethod);
		} else if (!colourCode.isEmpty() && !replenishmentMethod.isEmpty()) {
			return productRepository.findByBarcodeInAndTwoFilters(VERSION, barcodes, COLOUR_CODE, colourCode, OUTLET_PRODUCT, replenishmentMethod);
		}  else if (!stroke.isEmpty()) {
			return productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, STROKE_NUMBER, stroke);
		} else if (!colourCode.isEmpty()) {
			return productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, COLOUR_CODE, colourCode);
		} else if (!replenishmentMethod.isEmpty()) {
			return productRepository.findByBarcodeInAndOneFilter(VERSION, barcodes, OUTLET_PRODUCT, replenishmentMethod);
		} else if (!barcodeType.isEmpty()) {
			if (enumValue != null) {
				return productRepository.findByBarcodeAndFilteredAttributeIn(VERSION, BARCODES + barcodeType, barcodes);
			} else {
				throw new NoProductFoundException("Invalid barcodeType. No Product found with the entered barcodeType " + barcodeType);
			}
		}  else {
			return productRepository.findByBarcodeIn(VERSION, BARCODE_UPC, barcodes);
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
	 * 		if the provided enum value is invalid.
	 */
	private static void checkValidEnum(final Class enumName, final String enumValue) {
		if (!EnumUtils.isValidEnum(enumName, enumValue)) {
			throw new ValidationException(enumValue + " is not supported.");
		}
	}

	private void save(final Product Product) {
		productRepository.save(Product);
	}

}
