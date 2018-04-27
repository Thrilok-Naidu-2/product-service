package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.mongodb.BulkWriteResult;
import org.bson.BsonArray;
import org.bson.BsonDocument;
import org.bson.BsonString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

public class ProductRepositoryImpl implements ProductReferenceDataBulkUpdate {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String COLOUR_CODE = "colours.code";

	private static final String COLOUR_DESCRIPTIONS = "colours.$.descriptions";

	private final MongoTemplate mongoTemplate;

	@Autowired
	public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public void bulkUpdateColours(final ColoursDelta delta) {
		//TODO add proper logging and tracing

		logger.info("Bul update is started for delta: " + delta);

		List<Pair<Query, Update>> bulkOperations = new ArrayList<>();

		List<Pair<Query, Update>> colourUpdateQueries = getColourUpdateQueries(delta.getColoursChanged());
		bulkOperations.addAll(colourUpdateQueries);

		Map<String, Colour> coloursAdded = delta.getColoursAdded();

		Map<String, Colour> coloursChanged = delta.getColoursChanged();

		if (bulkOperations.isEmpty()) {
			logger.info("Nothing to update for colours.");
			return;
		}

		BulkOperations bulkUpdate = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, Product.class);

		bulkUpdate.updateMulti(bulkOperations);

		BulkWriteResult bulkWriteResult = bulkUpdate.execute();

		if (!bulkWriteResult.isAcknowledged()) {
			logger.error("BulkOperations were not acknowledged for delta: " + delta);
		}

		logger.info("Matched count: " + bulkWriteResult.getMatchedCount());
		logger.info("Inserted count: " + bulkWriteResult.getInsertedCount());
		logger.info("Removed count: " + bulkWriteResult.getRemovedCount());
		logger.info("Modified count: " + bulkWriteResult.getModifiedCount());

	}

	private List<Pair<Query, Update>> getColourUpdateQueries(Map<String, Colour> coloursChanged) {
		return coloursChanged.entrySet().stream().map(entry -> getColourUpdateQuery(entry.getKey(), entry.getValue())).collect(toList());
	}

	private Pair<Query, Update> getColourUpdateQuery(String colourCode, Colour colour) {
		Criteria criteria = new Criteria(COLOUR_CODE).is(colourCode);
		Query query = new Query().addCriteria(criteria);
		return Pair.of(query, new Update().set(COLOUR_DESCRIPTIONS, buildDescriptionsAsBson(colour.getDescriptions())));
	}

	private BsonArray buildDescriptionsAsBson(List<ColourDescription> colourDescriptions) {

		List<BsonDocument> bsonDescriptions = colourDescriptions
				.stream()
				.map(desc ->
						new BsonDocument()
								.append("description", new BsonString(desc.getDescription()))
								.append("language", new BsonString(desc.getLanguage())))
				.collect(toList());

		return new BsonArray(bsonDescriptions);
	}

	@Override
	public void bulkUpdatePrimarySizes(final SizesDelta delta) {

	}

	@Override
	public void bulkUpdateSecondarySizes(final SizesDelta delta) {

	}
}
