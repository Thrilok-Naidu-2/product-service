package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


@Component
public class ProductFactory {

    public  static Product getProduct_001() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType("Hard Goods");
        product.setMerchandiseCat("A51020102");
        product.setProductCategory("Variant");
        product.setWeight("0.000");
        product.setStatus("Production");
        product.setOutletProduct("N");
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Chocolate Cake");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final LocalDate lDate = LocalDate.parse("20110217", format);
        product.setCreatedOn(lDate);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        final LocalDateTime result = LocalDateTime.ofInstant(instant, ZoneId.of(ZoneOffset.UTC.getId()));
        product.setCreatedTimestamp(result);
        final LocalDate lDate2 = LocalDate.parse("20170314", format);
        product.setLastChange(lDate2);
        return product;
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType("Hard Goods");
        product.setMerchandiseCat("A51020102");
        product.setProductCategory("Variant");
        product.setWeight("0.000");
        product.setStatus("Production");
        product.setOutletProduct("Y");
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final LocalDate lDate = LocalDate.parse("20100217", format);
        product.setCreatedOn(lDate);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        final LocalDateTime result = LocalDateTime.ofInstant(instant, ZoneId.of(ZoneOffset.UTC.getId()));
        product.setCreatedTimestamp(result);
        final LocalDate lDate2 = LocalDate.parse("20170304", format);
        product.setLastChange(lDate2);
        return product;
    }


}
