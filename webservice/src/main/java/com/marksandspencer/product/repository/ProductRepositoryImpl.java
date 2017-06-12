package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.microsoft.azure.documentdb.Database;
import com.microsoft.azure.documentdb.DocumentClient;
import com.microsoft.azure.documentdb.DocumentCollection;
import com.microsoft.azure.documentdb.StoredProcedure;
import com.mongodb.BasicDBObject;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.query.Criteria.where;

/**
 * Custom complex repository methods for grouping and nested grouping of products.
 */
public class ProductRepositoryImpl implements ProductRepositoryGrouping {
    @Value("${spring.data.mongodb.documentDb}")
    private Boolean isDocumentDb;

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

    private static final String PRODUCT_ID_ATTRIBUTE = "productId";

    private static final String PRODUCT_IDS_LABEL = "productIds";

    @Autowired
    private DocumentClient documentClient;

    private static final String DATABASE_NAME = "regDB";

    private static final String COLLECTION_NAME = "Product";

    private static final String GROUPED_SPROC_ID = "cube";

    private static final String SEARCH_QUERY = "SELECT * FROM root r WHERE r.id='%s'";

    private DocumentCollection cachedCollection;

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    private DocumentCollection getCollection() {
        if (cachedCollection == null) {
            Database database = documentClient.queryDatabases(
                    String.format(SEARCH_QUERY, DATABASE_NAME), null)
                    .getQueryIterable().toList().get(0);
            cachedCollection = documentClient
                    .queryCollections(database.getSelfLink(), String.format(SEARCH_QUERY, COLLECTION_NAME), null)
                    .getQueryIterable().toList().get(0);
        }
        return cachedCollection;
    }

    private Map<String, Object> getDimension(String group) {
        Map<String, Object> dimension = new HashMap<>();
        dimension.put("field", group);
        return dimension;
    }

    private List<Map<String, Object>> getDimensions(String... groups) {
        return Arrays.stream(groups).map(group -> getDimension(group)).collect(Collectors.toList());
    }

    private Map<String, Object> getMetric(String field) {
        Map<String, Object> metric = new HashMap<>();
        metric.put("field", field);
        metric.put("f", "uniqueValues");
        return metric;
    }

    private List<Map<String, Object>> getMetrics(String... fields) {
        return Arrays.stream(fields).map(field -> getMetric(field)).collect(Collectors.toList());
    }

    private String getFilterQuery(String searchAttribute, List<String> searchValues, String filterAttribute, String filterValue) {
        String query = String.format("SELECT * FROM Product p WHERE p.%s IN ('" + StringUtils.join(searchValues, "','") + "')", searchAttribute);
        if (!filterValue.isEmpty()) {
            query += String.format(" AND p.%s='%s'", filterAttribute, filterValue);
        }
        return query;
    }

    private Map<String, Object> getSprocConfig(List<?> dimensions, List<?> metrics, String filterQuery) {
        Map<String, Object> config = new HashMap<>();

        config.put("dimensions", dimensions);
        config.put("metrics", metrics);

        Map<String, Object> configWrapper = new HashMap<>();
        configWrapper.put("cubeConfig", config);
        configWrapper.put("filterQuery", filterQuery);

        return configWrapper;
    }

    private List<Group> transformResponse(JSONObject response, String topGrouping, String nestedGrouping) {
        JSONArray responseSet = response.getJSONObject("savedCube").getJSONArray("cellsAsCSVStyleArray");
        HashMap<String, Group> groups = new HashMap<>();
        for (int i = 1; i < responseSet.length(); i++) {
            JSONArray responseGroup = responseSet.getJSONArray(i);
            String strokeNumber = responseGroup.getString(0);
            Group existingGroup = groups.get(strokeNumber);
            if (existingGroup == null) {
                existingGroup = new Group();
                existingGroup.setGroup(strokeNumber);
                existingGroup.setGrouping(topGrouping);
                groups.put(strokeNumber, existingGroup);
            }
            Group mainGroup;
            if (nestedGrouping == null) {
                mainGroup = existingGroup;
            } else {
                if (existingGroup.getNestedGrouping() == null) {
                    existingGroup.setNestedGrouping(nestedGrouping);
                    existingGroup.setNestedGroups(new ArrayList<Group>());
                }
                Group nestedGroup = new Group();
                String colourCode = responseGroup.getString(1);
                nestedGroup.setGroup(colourCode);
                nestedGroup.setGrouping(nestedGrouping);
                existingGroup.getNestedGroups().add(nestedGroup);
                mainGroup = nestedGroup;
            }
            List<String> productIds = new ArrayList<>();
            int productIdsIndex = nestedGrouping == null ? 2 : 3;
            JSONArray jsonProductIds = responseGroup.getJSONArray(productIdsIndex);
            for (int j = 0; j < jsonProductIds.length(); j++) {
                productIds.add(jsonProductIds.getString(j));
            }
            mainGroup.setProductIds(productIds);
        }
        return groups.values().stream().collect(Collectors.toList());
    }

    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilterInDocumentDb(String topGroup, String nestedGroup, String searchAttribute, List<String> searchValues, String filterAttribute, String filterValue) {
        DocumentCollection collection = getCollection();
        StoredProcedure sproc = documentClient.queryStoredProcedures(collection.getSelfLink(), String.format(SEARCH_QUERY, GROUPED_SPROC_ID), null)
                .getQueryIterable().toList().get(0);
        try {
            List<Map<String, Object>> dimensions = nestedGroup == null ? getDimensions(topGroup) : getDimensions(topGroup, nestedGroup);
            List<Map<String, Object>> metrics = getMetrics("_id");
            String filterQuery = getFilterQuery(searchAttribute, searchValues, filterAttribute, filterValue);
            Map<String, Object> sprocConfig = getSprocConfig(dimensions, metrics, filterQuery);

            JSONObject res = new JSONObject(documentClient.executeStoredProcedure(sproc.getSelfLink(), new Object[]{sprocConfig}).getResponseAsString());
            return transformResponse(res, topGroup, nestedGroup);
        } catch (Exception e) {
            System.out.println("Died here");
        }
        return null;
    }

    /**
     * Query for product IDs for products grouped by the provided attribute.
     * @param grouping The group to group products by.
     * @param aggregationOperations Any preceding operations to be done before grouping.
     */
    public List<Group> findProductIdsInGroup(final String grouping, final List<AggregationOperation> aggregationOperations) {
        aggregationOperations.add(getGroupingOperation(grouping));
        return getGroupedAggregationResults(aggregationOperations, grouping, null);
    }

    /**
     * Query for product IDs for products with a value matching one of the provided for the
     * search attribute with the provided name, grouped by the provided attribute.
     * @param grouping The group to group products by.
     * @param searchAttribute The attribute name to search values for.
     * @param searchValues The list of values to match a product with the given attribute against.
     */
    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, filter, filterValue);
        return findProductIdsInGroup(grouping, aggregationOperations);
    }

    @Override
    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
        return isDocumentDb ? findGroupsByGroupingWithAttributeWithOptionalFilterInDocumentDb(grouping, null, searchAttribute, searchValues, filter, filterValue) : findGroupsByGroupingWithAttributeWithOptionalFilter(grouping, searchAttribute, searchValues, filter, filterValue);
    }

        /**
         * Query for product IDs for products grouped by the provided attributes.
         * @param topGrouping The top-level group to group products by.
         * @param nestedGrouping The nested-level group to group products by.
         * @param aggregationOperations Any preceding operations to be done before grouping.
         */
    public List<Group> findProductIdsInNestedGroups(final String topGrouping, final String nestedGrouping, final List<AggregationOperation> aggregationOperations) {
        final List<GroupOperation> groupingOperations = getNestedGroupingOperations(topGrouping, nestedGrouping);
        aggregationOperations.addAll(groupingOperations);

        return getGroupedAggregationResults(aggregationOperations, topGrouping, nestedGrouping);
    }

    /**
     * Query for product IDs for products with a value matching one of the provided for the
     * search attribute with the provided name, grouped by the provided attributes.
     * @param topGrouping The top-level group to group products by.
     * @param nestedGrouping The nested-level group to group products by.
     * @param searchAttribute The attribute name to search values for.
     * @param searchValues The list of values to match a product with the given attribute against.
     */
    public List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilter(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, filter, filterValue);
        return findProductIdsInNestedGroups(topGrouping, nestedGrouping, aggregationOperations);
    }

    @Override
    public List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
        return isDocumentDb ? findGroupsByGroupingWithAttributeWithOptionalFilterInDocumentDb(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue) : findNestedGroupsByGroupingsWithAttributeWithOptionalFilter(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue);
    }

    private List<AggregationOperation> getMatchOperations(final String searchAttribute, final List<String> searchValues, final String filterAttribute, final String filterValue) {
        final List<AggregationOperation> aggregationOperations = new ArrayList<>();
        if (!filterValue.isEmpty()) {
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

    private GroupOperation getGroupingOperation(final String... groupings) {
        return group(groupings)
                .first(groupings[0]).as(GROUP_ATTRIBUTE) // return the top-level group value
                .addToSet(PRODUCT_ID_ATTRIBUTE).as(PRODUCT_IDS_LABEL); // return all product ids in this group(s)
    }

    private GroupOperation getNestedGroupingOperation(final String topGrouping, final String nestedGrouping) {
        return group(PARENT_QUERY_ATTRIBUTE_PREFIX + topGrouping)
                .first(PARENT_QUERY_ATTRIBUTE_PREFIX + topGrouping).as(GROUP_ATTRIBUTE) // return the top-level group value
                // return each nested group value
                .addToSet(new BasicDBObject(GROUP_ATTRIBUTE, DOLLAR + PARENT_QUERY_ATTRIBUTE_PREFIX + nestedGrouping)
                        .append(PRODUCT_IDS_LABEL, DOLLAR + PRODUCT_IDS_LABEL)) // return all product ids that satisfy this nested group
                        .as(NESTED_GROUPS_ATTRIBUTE);
    }

    private List<GroupOperation> getNestedGroupingOperations(final String topGrouping, final String nestedGrouping) {
        final List<GroupOperation> operations = new ArrayList<>();
        operations.add(getGroupingOperation(topGrouping, nestedGrouping));
        operations.add(getNestedGroupingOperation(topGrouping, nestedGrouping));

        return operations;
    }

    /**
     * Run a series of aggregation operations and set group names on each (nested) object returned.
     * @param aggregationOperations The aggregation operations to run.
     * @param topGrouping The top-level group to group products by.
     * @param nestedGrouping The nested-level group to group products by.
     */
    private List<Group> getGroupedAggregationResults(final List<AggregationOperation> aggregationOperations, final String topGrouping, final String nestedGrouping) {
        final List<Group> groups = getAggregationResults(aggregationOperations);
        // set each object's group name for use in deserialization; not ideal to do here
        for (Group group : groups) {
            group.setGrouping(topGrouping);
            final List<Group> nestedGroups = group.getNestedGroups();
            if (nestedGroups != null && nestedGrouping != null) {
                group.setNestedGrouping(nestedGrouping);
                nestedGroups.forEach(nestedGroup -> nestedGroup.setGrouping(nestedGrouping));
            }
        }
        return groups;
    }

    private List<Group> getAggregationResults(final List<AggregationOperation> aggregationOperations) {
        return mongoTemplate.aggregate(Aggregation.newAggregation(aggregationOperations),
                Product.class, Group.class).getMappedResults();
    }
}
