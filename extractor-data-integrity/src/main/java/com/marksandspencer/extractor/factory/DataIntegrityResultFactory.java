package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.ProductReconciliation;
import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;
import com.marksandspencer.helper.product.DataReconciliationHelper;

import java.util.ArrayList;
import java.util.Arrays;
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

		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setIdocNumber("0000001260934289");
		productReconciliation.setOffSet("");
		productReconciliation.setMessageId("");
		productReconciliation.setArticlesProcessed(Arrays.asList(new ProductReconciliation.Article("000000000060029668", "10")));

		ProductReconciliation productReconciliation1 = new ProductReconciliation();
		productReconciliation1.setIdocNumber("0000001260934288");
		productReconciliation1.setOffSet("");
		productReconciliation1.setMessageId("");
		productReconciliation1.setArticlesProcessed(Arrays.asList(new ProductReconciliation.Article("000000000020085678", "00")));

		ProductReconciliation productReconciliation2 = new ProductReconciliation();
		productReconciliation2.setIdocNumber("0000001260934274");
		productReconciliation2.setOffSet("");
		productReconciliation2.setMessageId("");
		productReconciliation2.setArticlesProcessed(createVariantArticleList());

		ProductReconciliation productReconciliation3 = new ProductReconciliation();
		productReconciliation3.setIdocNumber("0000001260934278");
		productReconciliation3.setOffSet("");
		productReconciliation3.setMessageId("");
		productReconciliation3.setArticlesProcessed(Arrays.asList(new ProductReconciliation.Article("000000000060000171", "00")));

		ProductReconciliation productReconciliation4 = new ProductReconciliation();
		productReconciliation4.setIdocNumber("0000001260934277");
		productReconciliation4.setOffSet("");
		productReconciliation4.setMessageId("");
		productReconciliation4.setArticlesProcessed(Arrays.asList(new ProductReconciliation.Article("000000000060019392", "10")));

		ProductReconciliation productReconciliation5 = new ProductReconciliation();
		productReconciliation5.setIdocNumber("0000001260934200");
		productReconciliation5.setOffSet("");
		productReconciliation5.setMessageId("");
		productReconciliation5.setArticlesProcessed(Arrays.asList(new ProductReconciliation.Article("000000000060019300", "10")));


		productReconciliationList.add(productReconciliation);
		productReconciliationList.add(productReconciliation1);
		productReconciliationList.add(productReconciliation2);
		productReconciliationList.add(productReconciliation3);
		productReconciliationList.add(productReconciliation4);
		productReconciliationList.add(productReconciliation5);

		return productReconciliationList;
	}

	public static List<ProductReconciliation.Article> createVariantArticleList() {

		List<ProductReconciliation.Article> articleList = new ArrayList<>();

		ProductReconciliation.Article article = new ProductReconciliation.Article("000000020031060001", VARIANT_PRODUCT_CATEGORY);
		ProductReconciliation.Article article1 = new ProductReconciliation.Article("000000020031060002", VARIANT_PRODUCT_CATEGORY);
		ProductReconciliation.Article article2 = new ProductReconciliation.Article("000000020031060003", VARIANT_PRODUCT_CATEGORY);
		ProductReconciliation.Article article3 = new ProductReconciliation.Article("000000020031060004", VARIANT_PRODUCT_CATEGORY);
		ProductReconciliation.Article article4 = new ProductReconciliation.Article("000000020031060005", VARIANT_PRODUCT_CATEGORY);
		ProductReconciliation.Article article5 = new ProductReconciliation.Article("000000020031060006", VARIANT_PRODUCT_CATEGORY);


		articleList.add(article);
		articleList.add(article1);
		articleList.add(article2);
		articleList.add(article3);
		articleList.add(article4);
		articleList.add(article5);

		return articleList;
	}
}
