package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.enums.ProductCategory;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.DeletedProduct;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;
import com.marksandspencer.helper.product.DataReconciliationHelper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {

    private static final String VARIANT_PRODUCT_CATEGORY = "02";

    private static final String SOURCE_TRANSACTION_ID = "0000001260934274";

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

    public static List<Product> createProductData() {
        List<Product> productList = new ArrayList<>();
        Product product = createVariantProduct(SOURCE_TRANSACTION_ID, "000000020031060001");
        Product product1 = createVariantProduct(SOURCE_TRANSACTION_ID, "000000020031060002");
        final Product product2 = createVariantProduct(SOURCE_TRANSACTION_ID, "000000020031060003");
        final Product product3 = createVariantProduct(SOURCE_TRANSACTION_ID, "000000020031060004");
        final Product product4 = createVariantProduct(SOURCE_TRANSACTION_ID, "000000020031060005");

        final Product product6 = createSingleOrSSArticle("0000001260934289", "000000000060029668");
        final Product product7 = createSingleOrSSArticle("0000001260934288", "000000000020085678");
        final Product product8 = createSingleOrSSArticle("0000001260934278", "000000000060000171");
        final Product product9 = createSingleOrSSArticle("0000001260934277", "000000000060019392");
        Product product10 = createSingleOrSSArticle("0000001260934282", "000000000021126754");
        product10.setLastUpdatedSource(retrieveTimeStamp("20200615000000"));

        productList.add(product);
        productList.add(product1);
        productList.add(product2);
        productList.add(product3);
        productList.add(product4);
        productList.add(product6);
        productList.add(product7);
        productList.add(product8);
        productList.add(product9);
        productList.add(product10);

        return productList;
    }

    public static List<DeletedProduct> createDeletedProductData() {
        List<DeletedProduct> deletedProductList = new ArrayList<>();

        DeletedProduct product11 = createDeletedProduct("000000000060000122");
        DeletedProduct product12 = createDeletedProduct("000000020031060006");

        deletedProductList.add(product11);
        deletedProductList.add(product12);

        return deletedProductList;
    }

    private static Product createVariantProduct(String idoc, String productId) {
        Product product = new Product();
        product.setProductId(productId);
        product.setSourceTransactionId(idoc);
        product.setStatus("05");
        product.setProductCategory(ProductCategory.VARIANT_ART);
        product.setLastUpdatedSource(retrieveTimeStamp("20180615000000"));
        return product;
    }


    private static Product createSingleOrSSArticle(String idoc, String productId) {
        Product product = new Product();
        product.setProductId(productId);
        product.setSourceTransactionId(idoc);
        product.setStatus("05");
        product.setProductCategory(ProductCategory.SINGLE_ART);
        product.setLastUpdatedSource(retrieveTimeStamp("20180615000000"));
        return product;
    }

    private static Instant retrieveTimeStamp(String createdTimeStamp) {
        LocalDateTime localDateTime = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse(createdTimeStamp, LocalDateTime::from);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }

    private static DeletedProduct createDeletedProduct(String productId) {
        DeletedProduct product = new DeletedProduct();
        product.setProductId(productId);
        product.setStatus("08");
        return product;
    }
}
