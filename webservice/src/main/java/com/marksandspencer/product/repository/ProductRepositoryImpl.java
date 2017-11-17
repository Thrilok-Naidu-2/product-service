package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.repository.cube.CubeResponseHandler;
import com.marksandspencer.product.repository.cube.CubeUtils;
import com.microsoft.azure.documentdb.DocumentClient;
import com.microsoft.azure.documentdb.DocumentClientException;
import com.mongodb.BasicDBObject;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.query.Criteria.where;

/**
 * Custom complex repository methods for grouping and nested grouping of products.
 */
public class ProductRepositoryImpl implements ProductRepositoryGrouping, ProductRepositorySearch {

    private static final String PRODUCT_FIELD_ID = "_id";

    private static final String PRODUCT_FIELD_DESCRIPTIONS = "productDescriptions";

    private static final String PRODUCT_FIELD_DESCRIPTIONS_TEXT_DESC = "textDesc";

    private static final String REGEX_OPTION_CASE_INSENSITIVE = "i";

    private static final String PRODUCT_FIELD_BARCODES_UPC = "barcodes.UPC";

    private static final String PRODUCT_FIELD_STROKE_NUMBER = "strokeNumber";

    private static final String PRODUCT_FIELD_COLOUR_CODE = "colourCode";

    private static final String PRODUCT_FIELD_ASSORTMENT_LIST_TYPE = "assortmentListType";

    private static final String PRODUCT_FIELD_STATUS = "status";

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

    private static final String STORED_PROCEDURE_GROUPING_ID = "cube";

    private static final String FIELD_ID = "_id";

    @Autowired
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) throws DocumentClientException {
        return isDocumentDb ? findGroupsByGroupingWithAttributeWithOptionalFilterInDocumentDb(grouping, null, searchAttribute, searchValues, filter, filterValue) : findGroupsByGroupingWithAttributeWithOptionalFilter(grouping, searchAttribute, searchValues, filter, filterValue);
    }

    @Override
    public List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) throws DocumentClientException {
        return isDocumentDb ? findGroupsByGroupingWithAttributeWithOptionalFilterInDocumentDb(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue)
                : findNestedGroupsByGroupingsWithAttributeWithOptionalFilter(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue);
    }

    @Override
    public Page<Product> findByParamsMatchRegex(String productIdRegex, String descriptionRegex, String barcodeRegex, String strokeNumberRegex, String colourCodeRegex, Pageable pageable, String assortmentListTypeRegex, String statusRegex) {
        Criteria criteria = new Criteria();

        if (isNotEmpty(productIdRegex)) {
            criteria = criteria.and(PRODUCT_FIELD_ID).regex(productIdRegex);
        }

        if (isNotEmpty(descriptionRegex)) {
            criteria = criteria.and(PRODUCT_FIELD_DESCRIPTIONS).elemMatch(Criteria.where(PRODUCT_FIELD_DESCRIPTIONS_TEXT_DESC).regex(descriptionRegex, REGEX_OPTION_CASE_INSENSITIVE));
        }

        if (isNotEmpty(barcodeRegex)) {
            criteria = criteria.and(PRODUCT_FIELD_BARCODES_UPC).regex(barcodeRegex);
        }

        if (isNotEmpty(strokeNumberRegex)) {
            criteria = criteria.and(PRODUCT_FIELD_STROKE_NUMBER).regex(strokeNumberRegex);
        }

        if (isNotEmpty(colourCodeRegex)) {
            criteria = criteria.and(PRODUCT_FIELD_COLOUR_CODE).regex(colourCodeRegex, REGEX_OPTION_CASE_INSENSITIVE);
        }

        if (isNotEmpty(assortmentListTypeRegex)) {
            criteria = criteria.and(PRODUCT_FIELD_ASSORTMENT_LIST_TYPE).regex(assortmentListTypeRegex);
        }

        if (isNotEmpty(statusRegex)) {
            criteria = criteria.and(PRODUCT_FIELD_STATUS).regex(assortmentListTypeRegex);
        }

        Query query = new Query().addCriteria(criteria).with(pageable);

        long total = mongoTemplate.count(query, Product.class);

        List<Product> products = mongoTemplate.find(query, Product.class);

        PageImpl<Product> page = new PageImpl<>(products, pageable, total);

        return page;
    }

    /**
     * For environments where DocumentDB is used, some (fairly standard) MongoDB functionality can't be used,
     * so we have to go with a different implementation - for now. When that functionality is enabled for
     * DocumentDB this can be scrapped.
     * Group product IDs by up to 2 groupings, with mandatory filter of the given multiple attribute values and an
     * optional filter of a given single attribute value.
     */
    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilterInDocumentDb(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filterAttribute, final String filterValue) throws DocumentClientException {
        // attributes to group by
        final List<Map<String, Object>> dimensions = CubeUtils.getDimensions(topGrouping, nestedGrouping);
        // attributes to return
        final List<Map<String, Object>> metrics = CubeUtils.getMetrics(FIELD_ID);
        // filter on those attributes
        final String filterQuery = CubeUtils.getFilterQuery(searchAttribute, searchValues, filterAttribute, filterValue);

        final JSONObject response = CubeUtils.executeStoredProcedure(documentClient, STORED_PROCEDURE_GROUPING_ID, dimensions, metrics, filterQuery);
        return CubeResponseHandler.transformResponseWithNestedGroups(response, topGrouping, nestedGrouping);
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
