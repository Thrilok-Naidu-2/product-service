package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductForm;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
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

	public static List<Group> getGroups() {
		final List<Group> groupList = new ArrayList<>();

		final Group group1 = new Group();
		group1.setGrouping("strokeNumber");
		group1.setGroup("1111");
		group1.setProductIds(getProductIdList(DEFAULT_PRODUCT_ID));

		final Group group2 = new Group();
		group2.setGrouping("strokeNumber");
		group2.setGroup("2222");
		group2.setProductIds(getProductIdList(DEFAULT_PRODUCT_ID_2));

		groupList.add(group1);
		groupList.add(group2);

		return groupList;
	}

	public static Group nestGroups(final List<Group> groups, final String group) {
		final Group topLevelGroup = new Group();
		topLevelGroup.setGrouping("strokeNumber");
		topLevelGroup.setNestedGrouping("colourCode");
		topLevelGroup.setGroup(group);
		topLevelGroup.setNestedGroups(groups);
		return topLevelGroup;
	}

	public static List<Group> getNestedGroups() {
		final List<Group> groupList = getGroups();
		final List<Group> nestedGroupList = new ArrayList<>();
		nestedGroupList.add(nestGroups(groupList, "Y0"));
		nestedGroupList.add(nestGroups(groupList, "Y1"));
		return nestedGroupList;
	}

	public static GroupList getGroupList() {
		final List<Group> groupList = getGroups();
		return new GroupList(groupList, "strokeNumber");
	}

	public static GroupList getNestedGroupList() {
		final List<Group> nestedGroupList = getNestedGroups();
		return new GroupList(nestedGroupList, "colourCode");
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
		product.setHierarchyLevel8("G10-1000T");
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
		product.setHierarchyLevel8("G10-1000T");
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
