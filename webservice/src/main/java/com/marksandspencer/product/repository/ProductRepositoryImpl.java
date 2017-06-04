package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.GroupedProductIds;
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

/**
 * Custom complex repository methods for grouping and nested grouping of products.
 */
public class ProductRepositoryImpl implements ProductRepositoryCustom {
    private final MongoTemplate mongoTemplate;

    private static final String DOLLAR = "$";

    /**
     * Prefix used in aggregation operations to access fields saved in
     * preceding aggregation operations.
     */
    private static final String PARENT_QUERY_ATTRIBUTE_PREFIX = "_id.";

    /**
     * Attribute names referring to fields in domain objects, to map
     * query results to POJOs.
     */
    private static final String GROUP_ATTRIBUTE = "group";

    private static final String NESTED_GROUPS_ATTRIBUTE = "nestedGroups";

    private static final String STROKE_NUMBER_ATTRIBUTE = "strokeNumber";

    private static final String PRODUCT_ID_ATTRIBUTE = "productId";

    private static final String PRODUCT_IDS_LABEL = "productIds";

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Query for product IDs for products grouped by the provided attribute.
     * @param group The group to group products by.
     * @param aggregationOperations Any preceding operations to be done before grouping.
     */
    public List<GroupedProductIds> findProductIdsInGroup(final String group, final List<AggregationOperation> aggregationOperations) {
        aggregationOperations.add(getGroupingOperation(group));
        return getGroupedAggregationResults(aggregationOperations, group, null);
    }

    /**
     * Query for product IDs for products with a value matching one of the provided for the
     * search attribute with the provided name, grouped by the provided attribute.
     * @param group The group to group products by.
     * @param searchAttribute The attribute name to search values for.
     * @param searchValues The list of values to match a product with the given attribute against.
     */
    @Override
    public List<GroupedProductIds> findProductIdsWithAttributeInGroupsWithStrokeFilter(final String group, final String searchAttribute, final List<String> searchValues, final String strokeNumber) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, STROKE_NUMBER_ATTRIBUTE, strokeNumber);
        return findProductIdsInGroup(group, aggregationOperations);
    }

    /**
     * Query for product IDs for products grouped by the provided attributes.
     * @param topGroup The top-level group to group products by.
     * @param nestedGroup The nested-level group to group products by.
     * @param aggregationOperations Any preceding operations to be done before grouping.
     */
    public List<GroupedProductIds> findProductIdsInNestedGroups(final String topGroup, final String nestedGroup, final List<AggregationOperation> aggregationOperations) {
        final List<GroupOperation> groupingOperations = getNestedGroupingOperations(topGroup, nestedGroup);
        aggregationOperations.addAll(groupingOperations);

        return getGroupedAggregationResults(aggregationOperations, topGroup, nestedGroup);
    }

    /**
     * Query for product IDs for products with a value matching one of the provided for the
     * search attribute with the provided name, grouped by the provided attributes.
     * @param topGroup The top-level group to group products by.
     * @param nestedGroup The nested-level group to group products by.
     * @param searchAttribute The attribute name to search values for.
     * @param searchValues The list of values to match a product with the given attribute against.
     */
    @Override
    public List<GroupedProductIds> findProductIdsWithAttributeInNestedGroupsWithStrokeFilter(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String strokeNumber) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, STROKE_NUMBER_ATTRIBUTE, strokeNumber);
        return findProductIdsInNestedGroups(topGroup, nestedGroup, aggregationOperations);
    }

    private List<AggregationOperation> getMatchOperations(final String searchAttribute, final List<String> searchValues, final String filterAttribute, final String filterValue) {
        final List<AggregationOperation> aggregationOperations = new ArrayList<>();
        if (!filterAttribute.isEmpty()) {
            aggregationOperations.add(getMatchAttributeValueOperation(filterAttribute, filterValue));
        }
        aggregationOperations.add(getMatchAttributeInListOperation(searchAttribute, searchValues));
        return aggregationOperations;
    }

    private MatchOperation getMatchAttributeValueOperation(final String searchAttribute, final String searchValue) {
        final Criteria criteria = where(searchAttribute).is(searchValue);
        return match(criteria);
    }

    private MatchOperation getMatchAttributeInListOperation(final String searchAttribute, final List<String> searchValues) {
        final Criteria criteria = where(searchAttribute).in(searchValues);
        return match(criteria);
    }

    private GroupOperation getGroupingOperation(final String... groups) {
        return group(groups)
                .first(groups[0]).as(GROUP_ATTRIBUTE) // return the top-level group value
                .addToSet(PRODUCT_ID_ATTRIBUTE).as(PRODUCT_IDS_LABEL); // return all product ids in this group(s)
    }

    private GroupOperation getNestedGroupingOperation(final String topGroup, final String nestedGroup) {
        return group(PARENT_QUERY_ATTRIBUTE_PREFIX + topGroup)
                .first(PARENT_QUERY_ATTRIBUTE_PREFIX + topGroup).as(GROUP_ATTRIBUTE) // return the top-level group value
                // return each nested group value
                .addToSet(new BasicDBObject(GROUP_ATTRIBUTE, DOLLAR + PARENT_QUERY_ATTRIBUTE_PREFIX + nestedGroup)
                        .append(PRODUCT_IDS_LABEL, DOLLAR + PRODUCT_IDS_LABEL)) // return all product ids that satisfy this nested group
                        .as(NESTED_GROUPS_ATTRIBUTE);
    }

    private List<GroupOperation> getNestedGroupingOperations(final String topGroup, final String nestedGroup) {
        final List<GroupOperation> operations = new ArrayList<>();
        operations.add(getGroupingOperation(topGroup, nestedGroup));
        operations.add(getNestedGroupingOperation(topGroup, nestedGroup));

        return operations;
    }

    /**
     * Run a series of aggregation operations and set group names on each (nested) object returned.
     * @param aggregationOperations The aggregation operations to run.
     * @param topGroup The top-level group to group products by.
     * @param nestedGroup The nested-level group to group products by.
     */
    private List<GroupedProductIds> getGroupedAggregationResults(final List<AggregationOperation> aggregationOperations, final String topGroup, final String nestedGroup) {
        final List<GroupedProductIds> groupedProductIdsList = getAggregationResults(aggregationOperations);
        // set each object's group name for use in deserialization; not ideal to do here
        for (GroupedProductIds groupedProductIds : groupedProductIdsList) {
            groupedProductIds.setGroupName(topGroup);
            final List<GroupedProductIds> nestedGroupedProductIdsList = groupedProductIds.getNestedGroups();
            if (nestedGroupedProductIdsList != null && nestedGroup != null) {
                groupedProductIds.setNestedGroupName(nestedGroup);
                nestedGroupedProductIdsList.forEach(nestedGroupedProductIds -> nestedGroupedProductIds.setGroupName(nestedGroup));
            }
        }
        return groupedProductIdsList;
    }

    private List<GroupedProductIds> getAggregationResults(final List<AggregationOperation> aggregationOperations) {
        return mongoTemplate.aggregate(Aggregation.newAggregation(aggregationOperations),
                Product.class, GroupedProductIds.class).getMappedResults();
    }
}
