package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneOffset;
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

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Autowired
	public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public List<SourceTransactionIds> findSourceTransactionIdsBetweenDates(final LocalDate dateFrom, final LocalDate dateTo) {
		Criteria criteria = new Criteria();
		criteria = criteria.where("lastUpdated").gte(Date.from(dateFrom.atStartOfDay().toInstant(ZoneOffset.UTC)))
				.lt(Date.from(dateTo.atStartOfDay().toInstant(ZoneOffset.UTC)));

		Aggregation agg = newAggregation(
				match(Criteria.where("lastUpdated").gte(Date.from(dateFrom.atStartOfDay().toInstant(ZoneOffset.UTC)))
						.lt(Date.from(dateTo.atStartOfDay().toInstant(ZoneOffset.UTC)))),
				group("sourceTransactionId").count().as("total"),
				project("total").and("sourceTransactionId").previousOperation(),
				sort(Sort.Direction.ASC, "sourceTransactionId")

		);


		//Convert the aggregation result into a List
		AggregationResults<SourceTransactionIds> groupResults
				= mongoTemplate.aggregate(agg, Product.class, SourceTransactionIds.class);
		List<SourceTransactionIds> result = groupResults.getMappedResults();

//		Query query = new Query();
//		query.addCriteria(criteria).fields().include("sourceTransactionId");
//		List<Product> list = mongoTemplate
//				.find(query, Product.class);
		return result;
	}
}
