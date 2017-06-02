package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;
import com.mongodb.BasicDBObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.query.Criteria.where;

public class ProductRepositoryImpl implements ProductRepositoryCustom {
    private final MongoTemplate mongoTemplate;

    private static final String GROUP_ATTRIBUTE = "group";

    private static final String GROUPS_ATTRIBUTE = "groups";

    private static final String GROUPED_VALUES_ATTRIBUTE = "groupValues";

    private static final String NESTED_VALUES_PARENT = "_id.";

    private static final String DOLLAR = "$";

    private static final String PRODUCT_ID_ATTRIBUTE = "productId";

    private static final String PRODUCT_IDS_LABEL = "productIds";

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<GroupedProductIds> findProductIdsInGroup(final String group, final List<AggregationOperation> aggregationOperations) {
        aggregationOperations.add(getGroupingOperation(group));
        return getAggregationResults(aggregationOperations);
    }

    @Override
    public List<GroupedProductIds> findProductIdsWithAttributeInGroups(final String group, final String attribute, final List<String> values) {
        final List<AggregationOperation> aggregationOperations = new ArrayList<>();
        aggregationOperations.add(getMatchAttributeInListOperation(attribute, values));
        return findProductIdsInGroup(group, aggregationOperations);
    }

    public List<GroupedProductIds> findProductIdsInNestedGroups(final String topGroup, final String nestedGroup, final List<AggregationOperation> aggregationOperations) {
        final List<GroupOperation> groupingOperations = getNestedGroupingOperations(topGroup, nestedGroup);
        aggregationOperations.addAll(groupingOperations);

        return mongoTemplate.aggregate(Aggregation.newAggregation(aggregationOperations),
                Product.class, GroupedProductIds.class).getMappedResults();
    }

    @Override
    public List<GroupedProductIds> findProductIdsWithAttributeInNestedGroups(final String topGroup, final String nestedGroup, final String filterAttribute, final List<String> filterValues) {
        final List<AggregationOperation> aggregationOperations = new ArrayList<>();
        aggregationOperations.add(getMatchAttributeInListOperation(filterAttribute, filterValues));
        return findProductIdsInNestedGroups(topGroup, nestedGroup, aggregationOperations);
    }

    private MatchOperation getMatchAttributeInListOperation(final String attribute, final List<String> values) {
        final Criteria criteria = where(attribute).in(values);
        return match(criteria);
    }

    private GroupOperation getGroupingOperation(final String... groups) {
        return group(groups)
                .first(groups[0]).as(GROUP_ATTRIBUTE)
                .addToSet(PRODUCT_ID_ATTRIBUTE).as(GROUPED_VALUES_ATTRIBUTE);
    }

    private GroupOperation getNestedGroupingOperation(final String topGroup, final String nestedGroup) {
        return group(NESTED_VALUES_PARENT + topGroup)
                .first(NESTED_VALUES_PARENT + topGroup).as(GROUP_ATTRIBUTE)
                .addToSet(new BasicDBObject(GROUP_ATTRIBUTE, DOLLAR + NESTED_VALUES_PARENT + nestedGroup)
                        .append(GROUPED_VALUES_ATTRIBUTE, DOLLAR + GROUPED_VALUES_ATTRIBUTE))
                        .as(GROUPS_ATTRIBUTE);
    }

    private List<GroupOperation> getNestedGroupingOperations(final String topGroup, final String nestedGroup) {
        final List<GroupOperation> operations = new ArrayList<>();
        operations.add(getGroupingOperation(topGroup, nestedGroup));
        operations.add(getNestedGroupingOperation(topGroup, nestedGroup));

        return operations;
    }

    private List<GroupedProductIds> getAggregationResults(final List<AggregationOperation> aggregationOperations) {
        return mongoTemplate.aggregate(Aggregation.newAggregation(aggregationOperations),
                Product.class, GroupedProductIds.class).getMappedResults();
    }
}
