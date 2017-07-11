package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductDescription;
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

	private static final String DEFAULT_PRODUCT_ID = "1234";

	private static final String DEFAULT_PRODUCT_ID_2 = "5678";

	private static final String COLOUR_CODE = "Y0";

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
		final ProductDescription description_one = new ProductDescription();
		description_one.setTextDesc("Lovely black dress");
		description_one.setTextDescType(ProductDescription.TextDescType.LONG);
		final List<ProductDescription> descriptionList_one = new ArrayList<>();
		descriptionList_one.add(description_one);
		list_one.setProductDescriptions(descriptionList_one);
		list_one.setProductType("Dress");
		final Product.Barcodes barcodes_one = new Product.Barcodes();
		barcodes_one.setUpc("06478637");
		list_one.setBarcodes(barcodes_one);
		list_one.setStrokeNumber("1137");
		list_one.setColourCode(COLOUR_CODE);

		final ProductListing list_two = new ProductListing();
		list_two.setProductId("78945");
		final ProductDescription description_two = new ProductDescription();
		description_two.setTextDesc("Suave blue trousers");
		description_two.setTextDescType(ProductDescription.TextDescType.LONG);
		final List<ProductDescription> descriptionList_two = new ArrayList<>();
		descriptionList_two.add(description_two);
		list_two.setProductDescriptions(descriptionList_two);
		list_two.setProductType("Trousers");
		final Product.Barcodes barcodes_two = new Product.Barcodes();
		barcodes_two.setUpc("06478638");
		list_two.setBarcodes(barcodes_two);
		list_two.setStrokeNumber("1138");
		list_two.setColourCode("Y1");
		final Product.Size size =  new Product.Size();
		size.setPrimarySizeDesc("primary");
		size.setprimarySizeIndex("00");
		size.setSecondarySizeDesc("secondary");
		size.setSecondarySizeIndex("01");
		list_two.setSize(size);

		productListings.add(list_one);
		productListings.add(list_two);

		final PageImpl<ProductListing> pageProductListings;
		pageProductListings = new PageImpl<>(productListings);

		return pageProductListings;
	}

	public static List<ProductListing> getProductListNoPage() {

		final List<ProductListing> productListings  = new ArrayList<>();

		final ProductListing list_one = new ProductListing();
		list_one.setProductId("1234");
		final ProductDescription description_one = new ProductDescription();
		description_one.setTextDesc("Lovely black dress");
		description_one.setTextDescType(ProductDescription.TextDescType.LONG);
		final List<ProductDescription> descriptionList_one = new ArrayList<>();
		descriptionList_one.add(description_one);
		list_one.setProductDescriptions(descriptionList_one);
		list_one.setProductType("Dress");
		final Product.Barcodes barcodes_one = new Product.Barcodes();
		barcodes_one.setUpc("06478637");
		list_one.setBarcodes(barcodes_one);
		list_one.setStrokeNumber("1137");
		list_one.setColourCode(COLOUR_CODE);

		final ProductListing list_two = new ProductListing();
		list_two.setProductId("78945");
		final ProductDescription description_two = new ProductDescription();
		description_two.setTextDesc("Suave blue trousers");
		description_two.setTextDescType(ProductDescription.TextDescType.LONG);
		final List<ProductDescription> descriptionList_two = new ArrayList<>();
		descriptionList_two.add(description_two);
		list_two.setProductDescriptions(descriptionList_two);
		list_two.setProductType("Trousers");
		final Product.Barcodes barcodes_two = new Product.Barcodes();
		barcodes_two.setUpc("06478638");
		list_two.setBarcodes(barcodes_two);
		list_two.setStrokeNumber("1138");
		list_two.setColourCode("Y1");

		productListings.add(list_one);
		productListings.add(list_two);

		final List<ProductListing> pageProductListings;
		pageProductListings = new ArrayList<>(productListings);

		return pageProductListings;
	}

	public static List<Product> getProductsList() {
		final List<Product> list = new ArrayList<>();
		list.add(ProductFactory.getProduct(DEFAULT_PRODUCT_ID));
		list.add(ProductFactory.getProduct("5678"));
		return list;
	}

	public static PageImpl<Product> getPageProductsList() {
		final List<Product> list = new ArrayList<>();
		list.add(ProductFactory.getProduct(DEFAULT_PRODUCT_ID));
		list.add(ProductFactory.getProduct("5678"));
		return new PageImpl<>(list);
	}

	private static List<String> getProductIdList(final String prefix) {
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

	private static Group nestGroups(final List<Group> groups, final String group) {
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
		nestedGroupList.add(nestGroups(groupList, COLOUR_CODE));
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

	private static Product getProduct(final String productId) {
		final Product product = new Product();
		product.setProductId(productId);
		final ProductDescription description_1 = new ProductDescription();
		description_1.setTextDesc("Flared trousers");
		description_1.setTextDescType(ProductDescription.TextDescType.LONG);
		final ProductDescription description_2 = new ProductDescription();
		description_2.setTextDescType(ProductDescription.TextDescType.TILL);
		description_2.setTextDesc("Trousers");
		final List<ProductDescription> descriptionList_1 = new ArrayList<>();
		descriptionList_1.add(description_1);
		descriptionList_1.add(description_2);
		product.setProductDescriptions(descriptionList_1);
		product.setProductCategory("Casual Wear");
		product.setParentProductId("1-2-1");
		product.setMerchandiseCat("Womenswear");
		final Product.Barcodes barcodes_2 = new Product.Barcodes();
		barcodes_2.setUpc("06478638");
		barcodes_2.setEan13("4445615533451");
		barcodes_2.setEan8("12345678");
		barcodes_2.setShortCode("123");
		product.setBarcodes(barcodes_2);
		product.setStatus("Active");
		product.setProductType("General");
		product.setStrokeNumber("100");
		product.setHierarchyLevel8("G10-1000T");
		product.setColourCode(COLOUR_CODE);
        product.setCreatedOn(getFormattedDate());
        product.setLastChange(getFormattedDate());
        product.setCreatedTimestamp(getFormattedTimestamp());
        product.setAlcoholPercentage("0.0");
        final Product.Size size =  new Product.Size();
        size.setPrimarySizeDesc("primary");
		size.setprimarySizeIndex("00");
		size.setSecondarySizeDesc("secondary");
		size.setSecondarySizeIndex("01");
		product.setSize(size);
		return product;
	}

	public static Product createProduct(final ProductForm productForm) {
		final Product product = new Product();
		if (StringUtils.isNotEmpty(productForm.getProductId())) {
			product.setProductId(productForm.getProductId());
		} else {
			product.setProductId("ID : " + UUID.randomUUID());
		}
		final ProductDescription description_1 = new ProductDescription();
		description_1.setTextDesc(productForm.getProductDescription());
		description_1.setTextDescType(ProductDescription.TextDescType.LONG);
		final List<ProductDescription> descriptionList_1 = new ArrayList<>();
		descriptionList_1.add(description_1);
		product.setProductDescriptions(descriptionList_1);
		product.setProductCategory("Casual Wear");
		product.setParentProductId("1-2-1");
		product.setMerchandiseCat("Womenswear");
		final Product.Barcodes barcodes_2 = new Product.Barcodes();
		barcodes_2.setUpc("06478638");
		product.setBarcodes(barcodes_2);
		product.setStatus("Active");
		product.setProductType(productForm.getProductType());
		product.setStrokeNumber("100");
		product.setHierarchyLevel8("G10-1000T");
		product.setColourCode(COLOUR_CODE);
		product.setProductType(productForm.getProductType());
		product.setCreatedOn(getFormattedDate());
		product.setLastChange(getFormattedDate());
		product.setCreatedTimestamp(getFormattedTimestamp());
		final Product.Size size =  new Product.Size();
		size.setPrimarySizeDesc("primary");
		size.setprimarySizeIndex("00");
		size.setSecondarySizeDesc("secondary");
		size.setSecondarySizeIndex("01");
		product.setSize(size);
		product.setColourDesc("RED");
		return product;
	}

	private static String getFormattedTimestamp() {
        final Date date = Date.from(Instant.now());
        final SimpleDateFormat timestampFormatter = new SimpleDateFormat(TIMESTAMP_FORMAT);
        return timestampFormatter.format(date);
    }

	private static String getFormattedDate() {
        final Date date = Date.from(Instant.now());
        final SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
        return formatter.format(date);
    }
}
