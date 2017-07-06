package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductDescription;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ProductFactory {

	private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final String TIMESTAMP_FORMAT = "yyyy-mm-dd hh:mm:ss";

    private static final String DATE_FORMAT = "yyyy-mm-dd";

	private static final ProductDescription PRODUCT_DESCRIPTION = new ProductDescription();

	private static final List<ProductDescription> PRODUCT_DESCRIPTION_LIST = new ArrayList<ProductDescription>() {{
            PRODUCT_DESCRIPTION.setTextDescType(ProductDescription.TextDescType.LONG);
            PRODUCT_DESCRIPTION.setTextDesc("\"1136 PANA PTX60 H/THEA Y0, 1SIZE\"");
            add(PRODUCT_DESCRIPTION);
	    }};

	private static final String PRODUCT_CATEGORY = "Casual Wear";

	private static final String PARENT_PRODUCT_ID = "1-2-1";

	private static final String MERCHANDISE_CAT = "Womenswear";

	private static final Product.Barcodes BARCODE =  new Product.Barcodes();

	private static final Product.Size SIZE =  new Product.Size();

	private static final String STATUS = "Active";

	private static final String PRODUCT_TYPE = "General";

	private static final String STROKE_NUMBER = "100";

	private static final String HIERARCHY_LEVEL_8 = "G10-1000T";

	private static final String COLOUR_CODE = "Y0";

	private static final String ALCOHOL_PERCENTAGE = "0.0";

	private static final String ean13 = "0123456701234";

	private static final String upc = "01234567";

	public static List<Product> getProductsList() {
		final List<Product> list = new ArrayList<>();
		list.add(ProductFactory.getProduct(DEFAULT_PRODUCT_ID));
		list.add(ProductFactory.getProduct("5678"));
		return list;
	}

	public static Product getDefaultProduct() {
		return ProductFactory.getProduct(DEFAULT_PRODUCT_ID);
	}

	private static Product getProduct(final String productId) {
		final Product product = new Product();
		product.setProductId(productId);
		product.setProductDescriptions(PRODUCT_DESCRIPTION_LIST);
		product.setProductCategory(PRODUCT_CATEGORY);
		product.setParentProductId(PARENT_PRODUCT_ID);
		product.setMerchandiseCat(MERCHANDISE_CAT);
		BARCODE.setEan13(ean13);
		BARCODE.setUpc(upc);
		BARCODE.setEan8(upc);
		BARCODE.setShortCode(ean13);
		product.setBarcodes(BARCODE);
		product.setStatus(STATUS);
		product.setProductType(PRODUCT_TYPE);
		product.setStrokeNumber(STROKE_NUMBER);
		product.setHierarchyLevel8(HIERARCHY_LEVEL_8);
		product.setColourCode(COLOUR_CODE);
        product.setCreatedOn(getFormattedDate());
        product.setLastChange(getFormattedDate());
        product.setCreatedTimestamp(getFormattedTimestamp());
        product.setAlcoholPercentage(ALCOHOL_PERCENTAGE);
		SIZE.setprimarySizeDesc("primary");
		SIZE.setprimarySizeIndex("00");
		SIZE.setsecondarySizeDesc("secondary");
		SIZE.setsecondarySizeIndex("01");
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
