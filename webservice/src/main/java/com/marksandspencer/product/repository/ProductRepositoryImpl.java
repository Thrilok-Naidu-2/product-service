package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIdsWrapper;
import com.mongodb.AggregationOutput;
import com.mongodb.BasicDBObject;
import com.mongodb.DBCollection;
import com.mongodb.DBObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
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
        final MatchOperation matchOperation = getMatchOperation(attribute, values);
        final GroupOperation groupOperation = getGroupOperation(group, PRODUCT_ID_ATTRIBUTE, PRODUCT_IDS_LABEL);
        final ProjectionOperation projectionOperation = getProjectOperation(PRODUCT_IDS_LABEL);

        return mongoTemplate.aggregate(Aggregation.newAggregation(
                matchOperation,
                groupOperation,
                projectionOperation
        ), Product.class, GroupedProductIds.class).getMappedResults();
    }

    @Override
    public List<GroupedProductIdsWrapper> findGroupedProductIdsByGroupedAttributeForAttributeIn(final String group, final String attribute, final List<String> values, final String groupedAttribute) {
        List<DBObject> aggregation = Arrays.asList(
                dbObj("$match", dbObj(
                        attribute, dbObj("$in", values)
                )),
                dbObj("$group", dbObj(
                        "_id", dbObj(group, "$" + group, groupedAttribute, "$" + groupedAttribute),
                        PRODUCT_IDS_LABEL, dbObj("$addToSet", "$_id")
                )),
                dbObj("$group", dbObj(
                        "_id", "$_id." + group,
                        GROUP_ATTRIBUTE, dbObj("$first", "$_id." + group),
                        "groupedProductIds", dbObj("$addToSet", dbObj(GROUP_ATTRIBUTE, "$_id." + groupedAttribute, PRODUCT_IDS_LABEL, "$" + PRODUCT_IDS_LABEL))
                ))
        );

        AggregationOutput queryOutput = runAggregation(aggregation);

        return StreamSupport.stream(queryOutput.results().spliterator(), false)
                .map(result -> mongoTemplate.getConverter().read(GroupedProductIdsWrapper.class, result))
                .collect(Collectors.toList());
    }

    private AggregationOutput runAggregation(List<DBObject> aggregation) {
        DBCollection collection = mongoTemplate.getCollection(COLLECTION_NAME);
        return collection.aggregate(aggregation);
    }

    private MatchOperation getMatchOperation(final String attribute, final List<String> values) {
        final Criteria criteria = where(attribute).in(values);
        return match(criteria);
    }

    private GroupOperation getGroupOperation(final String group, final String listId, final String listLabel) {
        return group(group)
                .first(group).as(GROUP_ATTRIBUTE)
                .addToSet(listId).as(listLabel);
    }

    private ProjectionOperation getProjectOperation(final String idsLabel) {
        return project(GROUP_ATTRIBUTE, idsLabel);
    }

    protected DBObject dbObj (String key, Object value) {
        return new BasicDBObject(key, value);
    }

    protected DBObject dbObj (Object ... objs) {
        DBObject dbObj = new BasicDBObject();
        if (objs.length % 2 == 0) {
            for (int i = 0; i < objs.length; i+=2) {
                dbObj.put((String)objs[i], objs[i+1]);
            }
        }
        return dbObj;
    }
}
