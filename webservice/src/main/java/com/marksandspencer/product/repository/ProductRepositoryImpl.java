package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.microsoft.azure.documentdb.Database;
import com.microsoft.azure.documentdb.DocumentClient;
import com.microsoft.azure.documentdb.DocumentCollection;
import com.microsoft.azure.documentdb.StoredProcedure;
import com.mongodb.BasicDBObject;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.query.Criteria.where;

/**
 * Custom complex repository methods for grouping and nested grouping of products.
 */
public class ProductRepositoryImpl implements ProductRepositoryGrouping {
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

    private Database db;

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<Group> queryMe() {
        //FeedResponse<Database> dbs = documentClient.queryDatabases("SELECT * from root", null);
        List<Database> dbList = documentClient.queryDatabases(
                "SELECT * FROM root r WHERE r.id='regDB'", null)
                .getQueryIterable().toList();
        db = dbList.get(0);
        List<DocumentCollection> collection = documentClient
                .queryCollections(db.getSelfLink(), "SELECT * FROM root r WHERE r.id='Product'", null)
                .getQueryIterable().toList();
        DocumentCollection productCollection = collection.get(0);
        List<StoredProcedure> sproc = documentClient.queryStoredProcedures(productCollection.getSelfLink(), "SELECT * FROM root r WHERE r.id='cube'", null)
                .getQueryIterable().toList();
        try {
//            Map<String, Object> sp = new HashMap<>();
//            Map<String, Object> sp2 = new HashMap<String, Object>();
//            sp2.put("groupBy", "strokeNumber");
//            sp2.put("field", "_id");
//            sp2.put("f", "uniqueValues");
//            sp.put("cubeConfig", sp2);

            Map<String, Object> d1 = new HashMap<>();
            d1.put("field", "strokeNumber");
            d1.put("type", "hierarchy");
            d1.put("f", "uniqueValues");

            Map<String, Object> d2 = new HashMap<>();
            d2.put("field", "colourCode");
            d2.put("type", "hierarchy");

//            Map<String, Object> d3 = new HashMap<>();
//            d3.put("field", "_id");
//            d3.put("f", "uniqueValues");

            List<Map<String, Object>> ds = new ArrayList<>();
            ds.add(d1);
            ds.add(d2);
            //ds.add(d3);

            Map<String, Object> metric = new HashMap<>();
            metric.put("field", "_id");
            metric.put("f", "uniqueValues");

            List<Map<String, Object>> ms = new ArrayList<>();
            ms.add(metric);

            Map<String, Object> cconfig = new HashMap<>();
            cconfig.put("dimensions", ds);
            cconfig.put("metrics", ms);

            Map<String, Object> params = new HashMap<>();
            params.put("cubeConfig", cconfig);

            JSONObject res = new JSONObject(documentClient.executeStoredProcedure(sproc.get(0).getSelfLink(), new Object[]{params}).getResponseAsString());
            System.out.println("RESPONSE");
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
    @Override
    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, filter, filterValue);
        return findProductIdsInGroup(grouping, aggregationOperations);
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
    @Override
    public List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilter(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, filter, filterValue);
        return findProductIdsInNestedGroups(topGrouping, nestedGrouping, aggregationOperations);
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
