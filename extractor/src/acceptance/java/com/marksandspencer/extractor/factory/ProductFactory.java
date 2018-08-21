package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.utils.files.FileUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProductFactory {
    private static final String productFileName = "sample-product.xml";

    private static final String productFileName_changed = "sample-product-updated.xml";

    private static final String i0022Message_colour_insertMessage = "referencedata/persistence/colour/messages/I0022-colour.xml";

    private static final String i0022Message_primarySize_insertMessage = "referencedata/persistence/size/primary/messages/I022-primary-size.xml";

    private static final String i0022Message_secondarySize_insertMessage = "referencedata/persistence/size/secondary/messages/I022-secondary-size.xml";


    public static String getI0016Message_SingleArticle_001() {
        return  FileUtils.readFile(productFileName);

    }

    public static String getI0016Message_SingleArticle_001_Changed() {
        return  FileUtils.readFile(productFileName_changed);

    }

    public  static Product getProduct_001() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Chocolate Cake");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        product.setStatus("Production");
        product.setOutletProduct("N");
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        product.setStatus("Production");
        product.setOutletProduct("Y");
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;

    }

    public static String getI022Message_colourCompleteMessage() {
        return  FileUtils.readFile(i0022Message_colour_insertMessage);
    }

    public static String getI022Message_primarySizeCompleteMessage() {
        return  FileUtils.readFile(i0022Message_primarySize_insertMessage);
    }

    public static String getI022Message_secondarySizeCompleteMessage() {
        return  FileUtils.readFile(i0022Message_secondarySize_insertMessage);
    }


}
