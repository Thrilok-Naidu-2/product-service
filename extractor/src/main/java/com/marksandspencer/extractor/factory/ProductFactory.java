package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.stereotype.Component;

/**
 * Created by c2072347 on 21/04/2017.
 */
@Component
public class ProductFactory {

    public  static Product getProduct_001() {
        final Product product = new Product();
        product.setArticleNo("article001");
        product.setArticleType("type001");
        product.setWeight("1.10kg");
        return product;
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setArticleNo("article001");
        product.setArticleType("type001_changed");
        product.setWeight("1.10lbs");
        return product;
    }


}
