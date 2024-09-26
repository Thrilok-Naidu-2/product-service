package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

@Repository
public class ProductVersionUpdater {

    private MongoTemplate mongoTemplate;

    @Autowired
    public ProductVersionUpdater(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public UpdateResult update(Product product) {
        Query query = new Query();
        query.addCriteria(Criteria.where("_id").is(product.getProductId()));
        Update update = Update.update("version", product.getVersion());
        UpdateResult updateResult = mongoTemplate.updateMulti(query, update, Product.class);
        return updateResult;

    }
}