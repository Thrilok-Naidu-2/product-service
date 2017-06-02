package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;
import com.marksandspencer.product.domain.wrappers.response.NestedGroupedProductIds;
import com.mongodb.AggregationOutput;
import com.mongodb.BasicDBObject;
import com.mongodb.DBCollection;
import com.mongodb.DBObject;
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

    private static final String PRODUCT_ID_ATTRIBUTE = "productId";

    private static final String PRODUCT_IDS_LABEL = "productIds";

    private static final String COLLECTION_NAME = "Product";

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<GroupedProductIds> findGroupedProductIdsForAttributeIn(final String group, final String attribute, final List<String> values) {
        final MatchOperation matchAttributeInListOperation = getMatchAttributeInListOperation(attribute, values);
        final GroupOperation groupOperation = getGroupOperation(group, PRODUCT_ID_ATTRIBUTE, PRODUCT_IDS_LABEL);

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

        final GroupOperation nestingGroupOperation = group("_id." + group)
                .first("_id." + group).as(GROUP_ATTRIBUTE)
                .addToSet(new BasicDBObject(GROUP_ATTRIBUTE, "$_id." + groupedAttribute)
                        .append(PRODUCT_IDS_LABEL, "$" + PRODUCT_IDS_LABEL))
                        .as("groupedProductIds");

        return mongoTemplate.aggregate(Aggregation.newAggregation(
                matchOperation,
                groupOperation,
                nestingGroupOperation
        ), Product.class, NestedGroupedProductIds.class).getMappedResults();
    }

    private AggregationOutput runAggregation(final List<DBObject> aggregation) {
        final DBCollection collection = mongoTemplate.getCollection(COLLECTION_NAME);
        return collection.aggregate(aggregation);
    }

    private MatchOperation getMatchAttributeInListOperation(final String attribute, final List<String> values) {
        final Criteria criteria = where(attribute).in(values);
        return match(criteria);
    }

    private GroupOperation getGroupOperation(final String group, final String listId, final String listLabel) {
        return group(group)
                .first(group).as(GROUP_ATTRIBUTE)
                .addToSet(listId).as(listLabel);
    }
}
