package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


@Component
public class ProductFactory {

    public static Product getProduct_001() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(Product.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory("Variant article");
        product.setStatus("05");
        product.setOutletProduct("N");
        product.setAssortmentListType(Product.AssortmentListType.OUTLET);
        product.setHierarchyLevel8("F8-1123");
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Chocolate Cake");
        description.setTextLanguage("EN");
        description.setTextDescType(Product.TextDescType.LONG);
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final Instant instant = Instant.parse("2016-03-14T13:23:03Z");
        product.setCreatedTimestamp(instant);
        return product;
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(Product.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory("Variant article");
        product.setStatus("05");
        product.setOutletProduct("Y");
        product.setAssortmentListType(Product.AssortmentListType.OUTLET);
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        description.setTextLanguage("EN");
        description.setTextDescType(Product.TextDescType.LONG);
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setCreatedTimestamp(instant);
        return product;
    }


}
