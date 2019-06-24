package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductBulkUpdateCount {

	private MongoTemplate mongoTemplate;

	public ProductBulkUpdateCount(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	public Long calculateBulkUpdateCount(List<Pair<Query, Update>> updateOperations) {
		Long productUpdateCount = 0L;
		for (Pair<Query, Update> updateOperation : updateOperations) {
			productUpdateCount += (mongoTemplate.count(updateOperation.getFirst(), Product.class));
		}
		return productUpdateCount;
	}

	public Long getTheCountInDB() {
		Long totalProductsCount;
		totalProductsCount = mongoTemplate.count(new Query(), Product.class);
		return totalProductsCount;
	}
}
