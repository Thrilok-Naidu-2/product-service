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

    private static final String GROUP_ATTRIBUTE = "group";

    private static final String ID_ATTRIBUTE = "productId";

    private static final String ID_LABEL = "productIds";

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<UnnamedGroupedProductId> findGroupedProductIdsForAttributeIn(final String group, final String attribute, final List<String> values) {
        final MatchOperation matchOperation = getMatchOperation(attribute, values);
        final GroupOperation groupOperation = getGroupOperation(group);
        final ProjectionOperation projectionOperation = getProjectOperation();

        return mongoTemplate.aggregate(Aggregation.newAggregation(
                matchOperation,
                groupOperation,
                projectionOperation
        ), Product.class, UnnamedGroupedProductId.class).getMappedResults();
    }

    private MatchOperation getMatchOperation(final String attribute, final List<String> values) {
        final Criteria criteria = where(attribute).in(values);
        return match(criteria);
    }

    private GroupOperation getGroupOperation(final String group) {
        return group(group)
                .first(group).as(GROUP_ATTRIBUTE)
                .addToSet(ID_ATTRIBUTE).as(ID_LABEL);
    }

    private ProjectionOperation getProjectOperation() {
        return project(GROUP_ATTRIBUTE, ID_LABEL);
    }
}
