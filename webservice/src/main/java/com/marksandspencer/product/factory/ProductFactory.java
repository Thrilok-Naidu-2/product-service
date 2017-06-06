package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.GroupedProductIds;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductForm;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIdsList;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageImpl;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ProductFactory {

	static final String DEFAULT_PRODUCT_ID = "1234";

	static final String DEFAULT_PRODUCT_ID_2 = "5678";

    private static final String TIMESTAMP_FORMAT = "yyyy-mm-dd hh:mm:ss";

    private static final String DATE_FORMAT = "yyyy-mm-dd";

	/**
	 * Create a mock list of products.
	 *
	 * @return list of mocked products
	 */
	public static PageImpl<ProductListing> getProductList() {

		final List<ProductListing> productListings  = new ArrayList<>();

		final ProductListing list_one = new ProductListing();
		list_one.setProductId("1234");
		list_one.setProductDescription("Lovely black dress");
		list_one.setProductType("Dress");
		list_one.setBarcode("06478637");
		list_one.setStrokeNumber("1137");
		list_one.setColourCode("Y0");

		final ProductListing list_two = new ProductListing();
		list_two.setProductId("78945");
		list_two.setProductDescription("Suave blue trousers");
		list_two.setProductType("Trousers");
		list_two.setBarcode("06478638");
		list_two.setStrokeNumber("1138");
		list_two.setColourCode("Y1");

		productListings.add(list_one);
		productListings.add(list_two);

		final PageImpl<ProductListing> pageProductListings;
		pageProductListings = new PageImpl<>(productListings);

		return pageProductListings;
	}

	public static List<Product> getProductsList() {
		final List<Product> list = new ArrayList<Product>();
		list.add(ProductFactory.getProduct(DEFAULT_PRODUCT_ID));
		list.add(ProductFactory.getProduct("5678"));
		return list;
	}

	public static PageImpl<Product> getPageProductsList() {
		final List list = new ArrayList();
		list.add(ProductFactory.getProduct(DEFAULT_PRODUCT_ID));
		list.add(ProductFactory.getProduct("5678"));
		return new PageImpl<>(list);
	}

	public static List<String> getProductIdList(final String prefix) {
		final List<String> productIds = new ArrayList<>();
		productIds.add(prefix + "0");
		productIds.add(prefix + "1");
		return productIds;
	}

	public static List<GroupedProductIds> getGroupedProductIds() {
		final List<GroupedProductIds> groupedProductIdsList = new ArrayList<>();

		final GroupedProductIds groupedProductIds1 = new GroupedProductIds();
		groupedProductIds1.setGroupName("strokeNumber");
		groupedProductIds1.setGroup("1111");
		groupedProductIds1.setProductIds(getProductIdList(DEFAULT_PRODUCT_ID));

		final GroupedProductIds groupedProductIds2 = new GroupedProductIds();
		groupedProductIds2.setGroupName("strokeNumber");
		groupedProductIds2.setGroup("2222");
		groupedProductIds2.setProductIds(getProductIdList(DEFAULT_PRODUCT_ID_2));

		groupedProductIdsList.add(groupedProductIds1);
		groupedProductIdsList.add(groupedProductIds2);

		return groupedProductIdsList;
	}

	public static GroupedProductIds nestGroupedProductIds(final List<GroupedProductIds> groupedProductIdsList, final String group) {
		final GroupedProductIds topLevelGroup = new GroupedProductIds();
		topLevelGroup.setGroupName("strokeNumber");
		topLevelGroup.setNestedGroupName("colourCode");
		topLevelGroup.setGroup(group);
		topLevelGroup.setNestedGroups(groupedProductIdsList);
		return topLevelGroup;
	}

	public static List<GroupedProductIds> getNestedGroupedProductIds() {
		final List<GroupedProductIds> groupedProductIdsList = getGroupedProductIds();
		final List<GroupedProductIds> nestedGroupedProductIdsList = new ArrayList<>();
		nestedGroupedProductIdsList.add(nestGroupedProductIds(groupedProductIdsList, "Y0"));
		nestedGroupedProductIdsList.add(nestGroupedProductIds(groupedProductIdsList, "Y1"));
		return nestedGroupedProductIdsList;
	}

	public static GroupedProductIdsList getGroupedProductIdsList() {
		final List<GroupedProductIds> groupedProductIdsList = getGroupedProductIds();
		return new GroupedProductIdsList(groupedProductIdsList, "strokeNumber");
	}

	public static GroupedProductIdsList getNestedGroupedProductIdsList() {
		final List<GroupedProductIds> nestedGroupedProductIdsList = getNestedGroupedProductIds();
		return new GroupedProductIdsList(nestedGroupedProductIdsList, "colourCode");
	}

	/**
	 * Default Product.
	 *
	 * @return default mock product object
	 */
	public static Product getProduct() {
		return ProductFactory.getProduct(DEFAULT_PRODUCT_ID);
	}

	/**
	 * The fields of Product with mock data added in.
	 *
	 * @return mocked product object
	 */

	public static Product getProduct(final String productId) {
		final Product product = new Product();
		product.setProductId(productId);
		product.setProductDescription("Trousers");
		product.setProductCategory("Casual Wear");
		product.setWeight("2 kg");
		product.setParentProductId("1-2-1");
		product.setMerchandiseCat("Womenswear");
		product.setBarcode("1234");
		product.setStatus("Active");
		product.setProductType("General");
		product.setStrokeNumber("100");
		product.setItemId("G10-1000T");
		product.setColourCode("Y0");
        product.setCreatedOn(getFormattedDate());
        product.setLastChange(getFormattedDate());
        product.setCreatedTimestamp(getFormattedTimestamp());
		return product;
	}

	public static Product createProduct(final ProductForm productForm) {
		final Product product = new Product();
		if (StringUtils.isNotEmpty(productForm.getProductId())) {
			product.setProductId(productForm.getProductId());
		} else {
			product.setProductId("ID : " + UUID.randomUUID());
		}
		product.setProductDescription(productForm.getProductDescription());
		product.setProductCategory("Casual Wear");
		product.setWeight("2 kg");
		product.setParentProductId("1-2-1");
		product.setMerchandiseCat("Womenswear");
		product.setBarcode("1234");
		product.setStatus("Active");
		product.setProductType(productForm.getProductType());
		product.setStrokeNumber("100");
		product.setItemId("G10-1000T");
		product.setColourCode("Y0");
		product.setProductType(productForm.getProductType());
		product.setCreatedOn(getFormattedDate());
		product.setLastChange(getFormattedDate());
		product.setCreatedTimestamp(getFormattedTimestamp());
		return product;
	}

    public static String getFormattedTimestamp() {
        final Date date = Date.from(Instant.now());
        final SimpleDateFormat timestampFormatter = new SimpleDateFormat(TIMESTAMP_FORMAT);
        return timestampFormatter.format(date);
    }

    public static String getFormattedDate() {
        final Date date = Date.from(Instant.now());
        final SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
        return formatter.format(date);
    }
}
