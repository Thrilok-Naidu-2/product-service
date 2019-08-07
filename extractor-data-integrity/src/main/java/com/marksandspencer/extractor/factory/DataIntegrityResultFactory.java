package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.ProductReconciliation;
import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;
import com.marksandspencer.helper.product.DataReconciliationHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataIntegrityResultFactory {

	private static final String VARIANT_PRODUCT_CATEGORY = "02";

	public static List<DataIntegrityResult> createDataIntegrityResultsList() {

		List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
		dataIntegrityResults.add(createDataIntegrityResult("ZMDB_ARTMAS05", "0000001261199301"));
		dataIntegrityResults.add(createDataIntegrityResult("ZMDB_ARTMAS05", "0000001261199302"));
		return dataIntegrityResults;

	}

	private static DataIntegrityResult createDataIntegrityResult(String iDocType, String idocNum) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		dataIntegrityResult.setiDocCountInMongo(1000L);
		dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setSourceTransactionId(iDocType + "_" + idocNum);
		return dataIntegrityResult;

	}

	public static List<SourceTransactionIdCount> getSourceTransactionIdCounts() {

		List<SourceTransactionIdCount> sourceTransactionIdCounts = new ArrayList<>();
		SourceTransactionIdCount obj = new SourceTransactionIdCount();
		obj.setTotal(1);
		obj.setSourceTransactionId("0000001260934283");
		sourceTransactionIdCounts.add(obj);

		obj = new SourceTransactionIdCount();
		obj.setTotal(1);
		obj.setSourceTransactionId("0000001260934292");
		sourceTransactionIdCounts.add(obj);

		obj = new SourceTransactionIdCount();
		obj.setTotal(2);
		obj.setSourceTransactionId("0000001260934293");
		sourceTransactionIdCounts.add(obj);

		obj = new SourceTransactionIdCount();
		obj.setTotal(2);
		obj.setSourceTransactionId("0000001261199301");
		sourceTransactionIdCounts.add(obj);

		return sourceTransactionIdCounts;

	}

	public static List<ProductReconciliation> createReconciliationData() {

		List<ProductReconciliation> productReconciliationList = new ArrayList<>();

		ProductReconciliation productVariantReconciliation = new ProductReconciliation();
		productVariantReconciliation.setIdocNumber("0000001260934274");
		productVariantReconciliation.setArticlesProcessed(createVariantArticleList());

		productReconciliationList.add(createProductReconciliation("0000001260934289", "000000000060029668", "10"));
		productReconciliationList.add(createProductReconciliation("0000001260934288", "000000000020085678", "00"));
		productReconciliationList.add(createProductReconciliation("0000001260934278", "000000000060000171", "00"));
		productReconciliationList.add(createProductReconciliation("0000001260934277", "000000000060019392", "10"));
		productReconciliationList.add(createProductReconciliation("0000001260934200", "000000000060019300", "10"));
		productReconciliationList.add(productVariantReconciliation);

		return productReconciliationList;
	}

	public static ProductReconciliation createProductReconciliation(String idocNumber, String productId, String productCategory) {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setIdocNumber(idocNumber);
		productReconciliation.setArticlesProcessed(createArticleList(productId, productCategory));
		return productReconciliation;
	}

	public static List<ProductReconciliation.Article> createArticleList(String productId, String category) {
		return Collections.singletonList(createArticle(productId, category));
	}

	public static List<ProductReconciliation.Article> createVariantArticleList() {

		List<ProductReconciliation.Article> articleList = new ArrayList<>();

		articleList.add(createArticle("000000020031060001", VARIANT_PRODUCT_CATEGORY));
		articleList.add(createArticle("000000020031060002", VARIANT_PRODUCT_CATEGORY));
		articleList.add(createArticle("000000020031060003", VARIANT_PRODUCT_CATEGORY));
		articleList.add(createArticle("000000020031060004", VARIANT_PRODUCT_CATEGORY));
		articleList.add(createArticle("000000020031060005", VARIANT_PRODUCT_CATEGORY));
		articleList.add(createArticle("000000020031060006", VARIANT_PRODUCT_CATEGORY));

		return articleList;
	}

	public static ProductReconciliation.Article createArticle(String productId, String category) {
		return new ProductReconciliation.Article(productId, category);
	}
}
