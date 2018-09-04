package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import com.marksandspencer.dataextract.helper.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.SortOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

@Component
public class StatusEventExtractQueries implements DataExtractQueries<ProductStatusEvent> {

	private final StatusEventRepository statusEventRepository;

	private final MongoTemplate mongoTemplate;

	@Autowired
	public StatusEventExtractQueries(final StatusEventRepository statusEventRepository, final MongoTemplate mongoTemplate) {
		this.statusEventRepository = statusEventRepository;
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public long count(final String status) {
		return findGroupedProductCount(status);
	}

	@Override
	public Page<ProductStatusEvent> findAllByMatchSortGroup(final Pageable pageable, final String status) {
		return findEarliestProductStatusEvent(status, pageable);
	}

	public long findGroupedProductCount(final String status) {

		MatchOperation filterStatus = Aggregation.match(new Criteria(Constant.STATUS_TEXT).is(status));
		GroupOperation groupByProductId = Aggregation.group(Constant.PRODUCT_ID);
		GroupOperation groupCount = Aggregation.group().count().as(Constant.COUNT_TEXT);

		Aggregation extractCountAggregation = Aggregation.newAggregation(filterStatus, groupByProductId, groupCount);
		AggregationResults<ProductStatusEvent> countResult = mongoTemplate.aggregate(extractCountAggregation, "StatusEventEntity_v1", ProductStatusEvent.class);
		return countResult.getMappedResults().get(0).getCount();
	}

	public Page<ProductStatusEvent> findEarliestProductStatusEvent(final String status, final Pageable pageable) {
		MatchOperation filterStatus = Aggregation.match(new Criteria(Constant.STATUS_TEXT).is(status));
		SortOperation sortByLastUpdatedSourceDesc = Aggregation.sort(new Sort(Sort.Direction.ASC, Constant.LAST_UPDATED_SOURCE));
		GroupOperation groupByProductId = Aggregation.group(Constant.PRODUCT_ID);
		GroupOperation projectRest = groupByProductId.first(Constant.PRODUCT_ID).as(Constant.PRODUCT_ID)
				.first(Constant.LAST_UPDATED_SOURCE).as(Constant.LAST_UPDATED_SOURCE)
				.first(Constant.STATUS_TEXT).as(Constant.STATUS_TEXT)
				.first(Constant.ASSORTMENT_LIST_TYPE).as(Constant.ASSORTMENT_LIST_TYPE)
				.first(Constant.VERSION).as(Constant.VERSION)
				.first(Constant.EVENT_TIME).as(Constant.EVENT_TIME);
		GroupOperation groupCount = Aggregation.group().count().as(Constant.COUNT_TEXT);

		Aggregation extractAggregation = Aggregation.newAggregation(filterStatus, sortByLastUpdatedSourceDesc, projectRest);
		AggregationResults<ProductStatusEvent> result = mongoTemplate.aggregate(extractAggregation, "StatusEventEntity_v1", ProductStatusEvent.class);

		Aggregation extractCountAggregation = Aggregation.newAggregation(filterStatus, groupByProductId, groupCount);
		AggregationResults<ProductStatusEvent> countResult = mongoTemplate.aggregate(extractCountAggregation, "StatusEventEntity_v1", ProductStatusEvent.class);
		long total = countResult.getMappedResults().get(0).getCount();
		PageImpl<ProductStatusEvent> page = new PageImpl<>(result.getMappedResults(), pageable, total);
		return page;
	}
}
