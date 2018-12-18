package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;

import java.time.Instant;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.sort;

/**
 * Custom complex repository methods for grouping and nested grouping of products.
 */
public class ProductRepositoryImpl implements ProductRepositoryDistinct {

	private final MongoTemplate mongoTemplate;

	@Value("${spring.data.mongodb.productCollectionName}")
	private String collectionName;

	@Autowired
	public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public List<SourceTransactionIdCount> findSourceTransactionIdsBetweenDates(final Instant dateFrom, final Instant dateTo, List<String> iDocsListFromSap) {

		Aggregation agg = newAggregation(
				match(Criteria.where("lastUpdatedSource").gte(dateFrom).lt(dateTo)),
				match(Criteria.where("sourceTransactionId").in(iDocsListFromSap)),
				group("sourceTransactionId").count().as("total"),
				project("total").and("sourceTransactionId").previousOperation(),
				sort(Sort.Direction.ASC, "sourceTransactionId")
		);

		//Convert the aggregation result into a List
		AggregationResults<SourceTransactionIdCount> groupResults
				= mongoTemplate.aggregate(agg, Product.class, SourceTransactionIdCount.class);
		List<SourceTransactionIdCount> result = groupResults.getMappedResults();


		return result;
	}

}
