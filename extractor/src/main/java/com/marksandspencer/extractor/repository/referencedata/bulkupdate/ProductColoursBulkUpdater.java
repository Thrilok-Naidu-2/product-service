package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.logging.Tracer;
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
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.persistence.ProductEnums.ColourChart.MANDS;
import static java.util.stream.Collectors.toList;

@Component("ProductColoursBulkUpdater")
public class ProductColoursBulkUpdater implements ProductColoursUpdater {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	protected final Tracer tracer = new Tracer(logger);

	private static final String COLOURS_FIELD = "colours";

	private static final String COLOUR_CODE_FIELD = "code";

	private static final String COLOUR_CHART_FIELD = "chart";

	private static final String COLOUR_DESCRIPTIONS_FIELD = "descriptions";

	private static final String DESCRIPTION_FIELD = "description";

	private static final String LANGUAGE_FIELD = "language";

	private static final String COLOUR_DESCRIPTIONS_UPDATE_PATH = COLOURS_FIELD + ".$." + COLOUR_DESCRIPTIONS_FIELD;

	private final MongoTemplate mongoTemplate;

	@Autowired
	public ProductColoursBulkUpdater(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public void updateProductColours(ColoursDelta delta) {
		String traceMessage = "Bulk update of product colours.";

		try {
			tracer.start(traceMessage);

			bulkUpdate(delta);

			tracer.end(traceMessage);
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	private void bulkUpdate(ColoursDelta delta) {
		logger.info("Colours delta: " + delta);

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
			logger.error("BulkOperations were not acknowledged.");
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
		Criteria criteria = new Criteria(COLOURS_FIELD).elemMatch(new Criteria(COLOUR_CODE_FIELD).is(colourCode).and(COLOUR_CHART_FIELD).is(MANDS.name()));
		Query query = new Query().addCriteria(criteria);
		return Pair.of(query, new Update().set(COLOUR_DESCRIPTIONS_UPDATE_PATH, buildDescriptionsAsBson(colour.getDescriptions())));
	}

	private BsonArray buildDescriptionsAsBson(List<ColourDescription> colourDescriptions) {

		List<BsonDocument> bsonDescriptions = colourDescriptions
				.stream()
				.map(desc ->
						new BsonDocument()
								.append(DESCRIPTION_FIELD, new BsonString(desc.getDescription()))
								.append(LANGUAGE_FIELD, new BsonString(desc.getLanguage())))
				.collect(toList());

		return new BsonArray(bsonDescriptions);
	}

}
