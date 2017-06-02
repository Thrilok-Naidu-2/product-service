package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;
import com.marksandspencer.product.domain.wrappers.response.NestedGroupedProductIds;
import com.mongodb.BasicDBObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.query.Criteria.where;

public class ProductRepositoryImpl implements ProductRepositoryCustom {
    private final MongoTemplate mongoTemplate;

    private static final String GROUP_ATTRIBUTE = "group";

    private static final String NESTED_VALUES_ATTRIBUTE = "groupedProductIds";

    private static final String NESTED_VALUES_PARENT = "_id.";

    private static final String DOLLAR = "$";

    private static final String PRODUCT_ID_ATTRIBUTE = "productId";

    private static final String PRODUCT_IDS_LABEL = "productIds";

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<GroupedProductIds> findGroupedProductIdsForAttributeIn(final String group, final String attribute, final List<String> values) {
        final MatchOperation matchAttributeInListOperation = getMatchAttributeInListOperation(attribute, values);
        final GroupOperation groupOperation = group(group)
                .first(group).as(GROUP_ATTRIBUTE)
                .addToSet(PRODUCT_ID_ATTRIBUTE).as(PRODUCT_IDS_LABEL);

        return mongoTemplate.aggregate(Aggregation.newAggregation(
                matchAttributeInListOperation,
                groupOperation
        ), Product.class, GroupedProductIds.class).getMappedResults();
    }

    @Override
    public List<NestedGroupedProductIds> findGroupedProductIdsByGroupedAttributeForAttributeIn(final String group, final String attribute, final List<String> values, final String groupedAttribute) {
        final MatchOperation matchOperation = getMatchAttributeInListOperation(attribute, values);

        final GroupOperation groupOperation = group(group, groupedAttribute)
                .addToSet(PRODUCT_ID_ATTRIBUTE).as(PRODUCT_IDS_LABEL);

        final GroupOperation nestingGroupOperation = group(NESTED_VALUES_PARENT + group)
                .first(NESTED_VALUES_PARENT + group).as(GROUP_ATTRIBUTE)
                .addToSet(new BasicDBObject(GROUP_ATTRIBUTE, DOLLAR + NESTED_VALUES_PARENT + groupedAttribute)
                        .append(PRODUCT_IDS_LABEL, DOLLAR + PRODUCT_IDS_LABEL))
                        .as(NESTED_VALUES_ATTRIBUTE);

        return mongoTemplate.aggregate(Aggregation.newAggregation(
                matchOperation,
                groupOperation,
                nestingGroupOperation
        ), Product.class, NestedGroupedProductIds.class).getMappedResults();
    }

    private MatchOperation getMatchAttributeInListOperation(final String attribute, final List<String> values) {
        final Criteria criteria = where(attribute).in(values);
        return match(criteria);
    }
}
