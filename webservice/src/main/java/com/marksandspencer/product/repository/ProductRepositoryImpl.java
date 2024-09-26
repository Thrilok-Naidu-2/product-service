package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.mongodb.BasicDBObject;
import org.springframework.beans.factory.annotation.Autowired;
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

import java.sql.Date;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isEmpty;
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

    private static final String PRODUCT_FIELD_UPC = "version.barcodes.upc";

    private static final String PRODUCT_FIELD_EAN8 = "version.barcodes.ean8";

    private static final String PRODUCT_FIELD_EAN13 = "version.barcodes.ean13";

    private static final String PRODUCT_FIELD_SHORTCODE = "version.barcodes.shortCode";

    private static final String PRODUCT_FIELD_STROKE_NUMBER = "strokeNumber";

    private static final String PRODUCT_FIELD_COLOUR_CODE = "colourCode";

    private static final String PRODUCT_FIELD_ASSORTMENT_LIST_TYPE = "assortmentListType";

    private static final String PRODUCT_FIELD_STATUS = "status";

    private static final String PRODUCT_FIELD_LAST_UPDATE_SOURCE = "lastUpdatedSource";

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
    public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        return findGroupsByGroupingWithAttributeWithOptionalFilter(grouping, searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
    }

    @Override
    public List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues,
                                                                                            final String filter, final String filterValue, final String filter2, final String filterValue2) {
        return findNestedGroupsByGroupingsWithAttributeWithOptionalFilter(topGrouping, nestedGrouping, searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
    }

    @Override
    public Page<Product> findByParamsMatchRegex(String productId, String description, String barcode, String barcodeType, String strokeNumber, String colourCode, String assortmentListType, String status, Instant updatedFrom, Instant updatedTo, Pageable pageable) {
        Criteria criteria = new Criteria();
        if (isNotEmpty(productId)) {
            criteria = criteria.and(PRODUCT_FIELD_ID).regex(productId);
        }

        if (isNotEmpty(description)) {
            criteria = criteria.and(PRODUCT_FIELD_DESCRIPTIONS).elemMatch(Criteria.where(PRODUCT_FIELD_DESCRIPTIONS_TEXT_DESC).regex(description, REGEX_OPTION_CASE_INSENSITIVE));
        }

        if (isNotEmpty(barcode)) {
            if (isEmpty(barcodeType)) {
                criteria = criteria.and(PRODUCT_FIELD_UPC).regex(barcode);
            } else if (isNotEmpty(barcodeType) && barcodeType.equals("upc")) {
                criteria = criteria.and(PRODUCT_FIELD_UPC).regex(barcode);
            } else if (isNotEmpty(barcodeType) && barcodeType.equals("shortCode")) {
                criteria = criteria.and(PRODUCT_FIELD_SHORTCODE).regex(barcode);
            } else if (isNotEmpty(barcodeType) && barcodeType.equals("ean8")) {
                criteria = criteria.and(PRODUCT_FIELD_EAN8).regex(barcode);
            } else if (isNotEmpty(barcodeType) && barcodeType.equals("ean13")) {
                criteria = criteria.and(PRODUCT_FIELD_EAN13).regex(barcode);
            }
        }

        if (isNotEmpty(strokeNumber)) {
            criteria = criteria.and(PRODUCT_FIELD_STROKE_NUMBER).regex(strokeNumber);
        }

        if (isNotEmpty(colourCode)) {
            criteria = criteria.and(PRODUCT_FIELD_COLOUR_CODE).regex(colourCode, REGEX_OPTION_CASE_INSENSITIVE);
        }

        if (isNotEmpty(assortmentListType)) {
            criteria = criteria.and(PRODUCT_FIELD_ASSORTMENT_LIST_TYPE).regex(assortmentListType);
        }

        if (isNotEmpty(status)) {
            criteria = criteria.and(PRODUCT_FIELD_STATUS).regex(status);
        }

        if (updatedFrom != null && updatedTo != null) {
            criteria = criteria.and(PRODUCT_FIELD_LAST_UPDATE_SOURCE).gte(Date.from(updatedFrom)).lte(Date.from(updatedTo));
        } else if (updatedFrom != null) {
            criteria = criteria.and(PRODUCT_FIELD_LAST_UPDATE_SOURCE).gte(Date.from(updatedFrom));
        } else if (updatedTo != null) {
            criteria = criteria.and(PRODUCT_FIELD_LAST_UPDATE_SOURCE).lte(Date.from(updatedTo));
        }

        Query query = new Query().addCriteria(criteria).with(pageable);

        List<Product> products = mongoTemplate.find(query, Product.class);

        long total = mongoTemplate.count(query.skip(-1).limit(-1), Product.class);

        PageImpl<Product> page = new PageImpl<Product>(products, pageable, total);

        return page;
    }

    /**
     * Query for product IDs for products with a value matching one of the provided for the
     * search attribute with the provided name, grouped by the provided attribute.
     *
     * @param grouping The group to group products by.
     * @param searchAttribute The attribute name to search values for.
     * @param searchValues The list of values to match a product with the given attribute against.
     */
    public List<Group> findGroupsByGroupingWithAttributeWithOptionalFilter(final String grouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
        return findProductIdsInGroup(grouping, aggregationOperations);
    }

    /**
     * Query for product IDs for products grouped by the provided attribute.
     *
     * @param grouping The group to group products by.
     * @param aggregationOperations Any preceding operations to be done before grouping.
     */
    public List<Group> findProductIdsInGroup(final String grouping, final List<AggregationOperation> aggregationOperations) {
        aggregationOperations.add(getGroupingOperation(grouping));
        return getGroupedAggregationResults(aggregationOperations, grouping, null);
    }


    /**
     * Query for product IDs for products grouped by the provided attributes.
     *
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
     *
     * @param topGrouping The top-level group to group products by.
     * @param nestedGrouping The nested-level group to group products by.
     * @param searchAttribute The attribute name to search values for.
     * @param searchValues The list of values to match a product with the given attribute against.
     */
    public List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilter(final String topGrouping, final String nestedGrouping, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2) {
        final List<AggregationOperation> aggregationOperations = getMatchOperations(searchAttribute, searchValues, filter, filterValue, filter2, filterValue2);
        return findProductIdsInNestedGroups(topGrouping, nestedGrouping, aggregationOperations);
    }

    private List<AggregationOperation> getMatchOperations(final String searchAttribute, final List<String> searchValues, final String filterAttribute, final String filterValue, final String filterAttribute2, final String filterValue2) {
        final List<AggregationOperation> aggregationOperations = new ArrayList<>();
        if (!filterValue.isEmpty() || !filterValue2.isEmpty()) {
            aggregationOperations.add(getMatchAttributeValueOperation(filterAttribute, filterValue, filterAttribute2, filterValue2));
        }
        aggregationOperations.add(getMatchAttributeInListOperation(searchAttribute, searchValues));
        return aggregationOperations;
    }

    private MatchOperation getMatchAttributeValueOperation(final String searchAttribute, final String searchValue, final String searchAttribute2, final String searchValue2) {
        Criteria criteria = new Criteria();
        if (!searchValue.isEmpty() && searchValue2.isEmpty()) {
            criteria = criteria.where(searchAttribute).is(searchValue);
        }
        if (!searchValue.isEmpty() && !searchValue2.isEmpty()) {
            criteria = criteria.where(searchAttribute).is(searchValue).and(searchAttribute2).is(searchValue2);
        }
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
     *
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

    @Override
    public Page<Product> listProductsByLastUpdatedSourceAndAssortmentListType(Optional<Instant> updatedFrom, final Optional<Instant> updatedTo, Optional<String> assortmentListType, final Pageable pageable) {
        Criteria criteria = new Criteria();
        if (updatedFrom.isPresent() && updatedTo.isPresent()) {
            criteria = criteria.where(PRODUCT_FIELD_LAST_UPDATE_SOURCE).gte(Date.from(updatedFrom.get())).lte(Date.from(updatedTo.get()));
        } else if (updatedFrom.isPresent()) {
            criteria = criteria.and(PRODUCT_FIELD_LAST_UPDATE_SOURCE).gte(Date.from(updatedFrom.get()));
        } else if (updatedTo.isPresent()) {
            criteria = criteria.and(PRODUCT_FIELD_LAST_UPDATE_SOURCE).lte(Date.from(updatedTo.get()));
        }
        if (assortmentListType.isPresent()) {
            criteria = criteria.and(PRODUCT_FIELD_ASSORTMENT_LIST_TYPE).regex(assortmentListType.get());
        }

        Query query = new Query().addCriteria(criteria).with(pageable);

        List<Product> products = mongoTemplate.find(query, Product.class);
        long total = mongoTemplate.count(query.skip(-1).limit(-1), Product.class);
        return new PageImpl<Product>(products, pageable, total);
    }
}
