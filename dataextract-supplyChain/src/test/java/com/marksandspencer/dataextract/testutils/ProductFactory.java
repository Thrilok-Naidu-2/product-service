package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.Product;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ProductFactory {

	private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final String TIMESTAMP_FORMAT = "yyyy-mm-dd hh:mm:ss";

    private static final String DATE_FORMAT = "yyyy-mm-dd";

	private static final String PRODUCT_DESCRIPTION = "Trousers";

	private static final String PRODUCT_CATEGORY = "Casual Wear";

	private static final String WEIGHT = "2 kg";

	private static final String PARENT_PRODUCT_ID = "1-2-1";

	private static final String MERCHANDISE_CAT = "Womenswear";

	private static final String BARCODE = "1234";

	private static final String STATUS = "Active";

	private static final String PRODUCT_TYPE = "General";

	private static final String STROKE_NUMBER = "100";

	private static final String HIERARCHY_LEVEL_8 = "G10-1000T";

	private static final String COLOUR_CODE = "Y0";

	public static List<Product> getProductsList() {
		final List<Product> list = new ArrayList<Product>();
		list.add(ProductFactory.getProduct(DEFAULT_PRODUCT_ID));
		list.add(ProductFactory.getProduct("5678"));
		return list;
	}

	public static Product getDefaultProduct() {
		return ProductFactory.getProduct(DEFAULT_PRODUCT_ID);
	}

	public static Product getProduct(final String productId) {
		final Product product = new Product();
		product.setProductId(productId);
/**		product.setProductDescription(PRODUCT_DESCRIPTION);
		product.setProductCategory(PRODUCT_CATEGORY);
		product.setWeight(WEIGHT);
		product.setParentProductId(PARENT_PRODUCT_ID);
		product.setMerchandiseCat(MERCHANDISE_CAT);
		product.setBarcode(BARCODE);
		product.setStatus(STATUS);
		product.setProductType(PRODUCT_TYPE);
		product.setStrokeNumber(STROKE_NUMBER);
		product.setHierarchyLevel8(HIERARCHY_LEVEL_8);
		product.setColourCode(COLOUR_CODE);
        product.setCreatedOn(getFormattedDate());
        product.setLastChange(getFormattedDate());
        product.setCreatedTimestamp(getFormattedTimestamp()); **/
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
