package com.marksandspencer.stack.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{applicationConfig.getCollectionName()}")
public class ProductPlaceholder {

    @Id
    private String productId;

}
