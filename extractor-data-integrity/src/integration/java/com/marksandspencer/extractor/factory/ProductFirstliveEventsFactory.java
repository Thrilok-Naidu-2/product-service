package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.DeletedFirstliveProduct;
import com.marksandspencer.extractor.domain.persistence.ProductFirstlive;
import com.marksandspencer.extractor.repository.DeletedProductRepository;
import com.marksandspencer.extractor.repository.ProductFirstliveRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ProductFirstliveEventsFactory {

    @Autowired
    private ProductFirstliveRepository productFirstliveRepository;

    @Autowired
    private DeletedProductRepository deleteProductRepository;

    public static List<ProductFirstlive> buildFirstliveActiveProducts() {
        final List<ProductFirstlive> productFirstliveList = new ArrayList<>();
        ProductFirstlive productFirstlive = new ProductFirstlive();
        final ProductFirstlive productFirstlive1 = new ProductFirstlive();
        productFirstlive.setProductId("000000060167984010");
        productFirstlive.setStatus("05");
        productFirstlive.setLastUpdatedSource(Instant.now());
        productFirstliveList.add(productFirstlive);

        productFirstlive1.setProductId("111111111100011124");
        productFirstlive1.setStatus("05");
        productFirstlive1.setLastUpdatedSource(Instant.now());
        productFirstliveList.add(productFirstlive1);


        return productFirstliveList;
    }

    public static List<DeletedFirstliveProduct> buildFirstliveDeletedProducts() {
        List<DeletedFirstliveProduct> productFirstliveDeletedProductList = new ArrayList<>();
        DeletedFirstliveProduct deletedFirstliveProduct = new DeletedFirstliveProduct();
        deletedFirstliveProduct.setProductId("000000021147685001");
        deletedFirstliveProduct.setLastUpdated(Instant.now());
        productFirstliveDeletedProductList.add(deletedFirstliveProduct);

        DeletedFirstliveProduct deletedFirstliveProduct1 = new DeletedFirstliveProduct();
        deletedFirstliveProduct1.setProductId("000000021117401003");
        deletedFirstliveProduct1.setLastUpdated(Instant.now());
        productFirstliveDeletedProductList.add(deletedFirstliveProduct1);

        return productFirstliveDeletedProductList;
    }
}
