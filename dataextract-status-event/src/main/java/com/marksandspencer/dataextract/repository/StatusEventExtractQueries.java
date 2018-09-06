package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.mapper.ProductStatusEventMapper;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.Constant;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOptions;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.SortOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

@Component
public class StatusEventExtractQueries implements DataExtractQueries<ProductStatusEventMapper> {

	private final StatusEventRepository statusEventRepository;

	private final MongoTemplate mongoTemplate;

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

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
	public Page<ProductStatusEventMapper> findAllByMatchSortGroup(final Pageable pageable, final String status) {
		return findEarliestProductStatusEvent(status, pageable);
	}

	public long findGroupedProductCount(final String status) {

		MatchOperation filterStatus = Aggregation.match(new Criteria(Constant.STATUS_TEXT).is(status));
		GroupOperation groupByProductId = Aggregation.group(Constant.PRODUCT_ID);
		GroupOperation groupCount = Aggregation.group().count().as(Constant.COUNT_TEXT);

		AggregationOptions allowDiskUseOption = Aggregation.newAggregationOptions().allowDiskUse(true).build();
		Aggregation extractCountAggregation = Aggregation.newAggregation(filterStatus, groupByProductId, groupCount);
		AggregationResults<ProductStatusEventMapper> countResult = mongoTemplate.aggregate(extractCountAggregation.withOptions(allowDiskUseOption), collectionName, ProductStatusEventMapper.class);
		if (CollectionUtils.isEmpty(countResult.getMappedResults())) {
			throw new NoExtractCreatedException("No product status events for " + status + ".");
		}
		return countResult.getMappedResults().get(0).getCount();
	}

	public Page<ProductStatusEventMapper> findEarliestProductStatusEvent(final String status, final Pageable pageable) {
		MatchOperation filterStatus = Aggregation.match(new Criteria(Constant.STATUS_TEXT).is(status));
		SortOperation sortByLastUpdatedSourceDesc = Aggregation.sort(new Sort(Sort.Direction.ASC, Constant.LAST_UPDATED_SOURCE));
		GroupOperation groupByProductId = Aggregation.group(Constant.PRODUCT_ID);
		GroupOperation projectRest = groupByProductId.first(Constant.PRODUCT_ID).as(Constant.PRODUCT_ID)
				.first(Constant.LAST_UPDATED_SOURCE).as(Constant.LAST_UPDATED_SOURCE)
				.first(Constant.STATUS_TEXT).as(Constant.STATUS_TEXT)
				.first(Constant.ASSORTMENT_LIST_TYPE).as(Constant.ASSORTMENT_LIST_TYPE)
				.first(Constant.VERSION).as(Constant.VERSION)
				.first(Constant.EVENT_TIME).as(Constant.EVENT_TIME)
				.first(Constant.ID_TEXT).as(Constant.EVENT_ID);
		GroupOperation groupCount = Aggregation.group().count().as(Constant.COUNT_TEXT);

		AggregationOptions allowDiskUseOption = Aggregation.newAggregationOptions().allowDiskUse(true).build();
		Aggregation extractAggregation = Aggregation.newAggregation(filterStatus, sortByLastUpdatedSourceDesc, projectRest);
		AggregationResults<ProductStatusEventMapper> result = mongoTemplate.aggregate(extractAggregation.withOptions(allowDiskUseOption), collectionName, ProductStatusEventMapper.class);

		Aggregation extractCountAggregation = Aggregation.newAggregation(filterStatus, groupByProductId, groupCount);
		AggregationResults<ProductStatusEventMapper> countResult = mongoTemplate.aggregate(extractCountAggregation.withOptions(allowDiskUseOption), collectionName, ProductStatusEventMapper.class);
		long total = countResult.getMappedResults().get(0).getCount();
		PageImpl<ProductStatusEventMapper> page = new PageImpl<>(result.getMappedResults(), pageable, total);
		return page;
	}
}
