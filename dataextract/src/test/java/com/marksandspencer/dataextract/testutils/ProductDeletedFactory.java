package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.ProductDeleted;
import com.marksandspencer.dataextract.domain.ProductEnums;
import com.marksandspencer.dataextract.domain.Version;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;


public class ProductDeletedFactory {


	private static final String aValidProductId = "111111111100011113";

	private static final String anotherValidProductId = "000000022498216004";

	private static final String anInValidProductId = "000000022498216005";

	/**
	 * This list of deleted products contains valid (lastUpdatedSource < 3 months) and not valid (lastUpdatedSource > 3 months) products
	 * */
	public static List<ProductDeleted> getProductsList() {
		final List<ProductDeleted> list = new ArrayList<>();

		List<ProductDeleted> expectedProductList = getExpectedProductsList();
		list.addAll(expectedProductList);

		Instant threeMonthsBack = ZonedDateTime.now(ZoneOffset.UTC).minusMonths(3).toInstant();
		list.add(ProductDeletedFactory.getDeletedProduct(anInValidProductId, threeMonthsBack));

		return list;
	}

	/**
	 * This list of product contains valid (lastUpdatedSource < 3 months) products only
	 * */
	public static List<ProductDeleted> getExpectedProductsList() {
		final List<ProductDeleted> list = new ArrayList<>();
		list.add(ProductDeletedFactory.getDeletedProduct(aValidProductId,Instant.now()));

		Instant twoMonthsBack = ZonedDateTime.now(ZoneOffset.UTC).minusMonths(2).toInstant();
		list.add(ProductDeletedFactory.getDeletedProduct(anotherValidProductId, twoMonthsBack));

		return list;
	}

	private static ProductDeleted getDeletedProduct(final String productId, Instant lastUpdatedSource) {
		final ProductDeleted product = new ProductDeleted();
		product.setProductId(productId);
		product.setStatus("05");
		product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
		product.setLastUpdatedSource(lastUpdatedSource);
		List<Version> versions = new ArrayList<>();
		Version version = getVersion();
		Version.Barcodes barCode = getStaticBarCode();
		version.setBarcodes(barCode);
		versions.add(version);
		product.setVersion(versions);
		return product;
	}

	private static Version.Barcodes getStaticBarCode() {
		List<String> shortCodes = asList("12345", "67890");
		List<String> ean8 = asList("12345678");
		List<String> ean13 = asList("0123456701234");
		List<String> upc = asList("01234567");
		Version.Barcodes barcode = new Version.Barcodes();
		barcode.setEan8(ean8);
		barcode.setUpc(upc);
		barcode.setEan13(ean13);
		barcode.setShortCode(shortCodes);
		return barcode;
	}

	private static Version getVersion() {
		Version version = new Version();
		version.setVersion(0);
		version.setDepth("Depth");
		version.setHeight("Height");
		version.setUnitsOfDimension("cm");
		version.setVolume("Volume");
		version.setUnitsOfVolume("ml");
		version.setGrossWeight("GrossWeight");
		return version;
	}
}
