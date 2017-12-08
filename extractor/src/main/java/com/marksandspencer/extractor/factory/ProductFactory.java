package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class ProductFactory {

    public  static Product getProduct_001() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setStatus("04");
        product.setOutletProduct("N");
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        Map<ProductEnums.BarcodeType, String> barcodes = new HashMap<ProductEnums.BarcodeType, String>();
        barcodes.put(ProductEnums.BarcodeType.UPC, "123");
        product.setBarcodes(barcodes);
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Chocolate Cake");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final Instant instant = Instant.parse("2016-03-14T13:23:03Z");
        product.setCreatedTimestamp(instant);
        return product;
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setStatus("05");
        product.setOutletProduct("Y");
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        Map<ProductEnums.BarcodeType, String> barcodes = new HashMap<ProductEnums.BarcodeType, String>();
        barcodes.put(ProductEnums.BarcodeType.UPC, "123");
        product.setBarcodes(barcodes);
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setCreatedTimestamp(instant);
        return product;
    }


}
