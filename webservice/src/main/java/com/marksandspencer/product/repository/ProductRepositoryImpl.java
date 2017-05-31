package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.response.UnnamedGroupedProductId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.query.Criteria.where;

public class ProductRepositoryImpl implements ProductRepositoryCustom {
    private final MongoTemplate mongoTemplate;

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<UnnamedGroupedProductId> aggregateIn(final String grouping, final List<String> strokeIds) {
        final MatchOperation matchOperation = getMatchOperation(strokeIds);
        final GroupOperation groupOperation = getGroupOperation(grouping);
        final ProjectionOperation projectionOperation = getProjectOperation();

        return mongoTemplate.aggregate(Aggregation.newAggregation(
                matchOperation,
                groupOperation,
                projectionOperation
        ), Product.class, UnnamedGroupedProductId.class).getMappedResults();
    }

    private MatchOperation getMatchOperation(final List<String> strokeIds) {
        final Criteria criteria = where("strokeNumber").in(strokeIds);
        return match(criteria);
    }

    private GroupOperation getGroupOperation(final String grouping) {
        return group(grouping)
                .addToSet(grouping).as("group")
                .addToSet("productId").as("productIds");
    }

    private ProjectionOperation getProjectOperation() {
        return project("group", "productIds");
    }
}
