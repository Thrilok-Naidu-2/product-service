package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants;
import com.marksandspencer.utils.logging.LoggingConstants;
import org.bson.BsonArray;
import org.bson.BsonDocument;
import org.bson.BsonString;
import org.springframework.beans.factory.annotation.Autowired;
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
import static org.codehaus.groovy.runtime.InvokerHelper.asList;

@Component("ProductColoursBulkUpdater")
public class ProductColoursBulkUpdater extends AbstractProductAttributeBulkUpdater implements ProductColoursUpdater {

	private static final String COLOURS_FIELD = "colours";

	private static final String COLOUR_CODE_FIELD = "code";

	private static final String COLOUR_CHART_FIELD = "chart";

	private static final String COLOUR_DESCRIPTIONS_FIELD = "descriptions";

	private static final String DESCRIPTION_FIELD = "description";

	private static final String LANGUAGE_FIELD = "language";

	private static final String COLOUR_DESCRIPTIONS_UPDATE_PATH = COLOURS_FIELD + ".$." + COLOUR_DESCRIPTIONS_FIELD;

	@Autowired
	public ProductColoursBulkUpdater(final MongoTemplate mongoTemplate) {
		super(mongoTemplate);
	}

	@Override
	public void updateProductColours(ColoursDelta delta) {
		updateProductAttributes(delta, "colour");
	}

	@Override
	protected List<Pair<Query, Update>> createUpdateOperations(ReferenceDataDelta delta) {
		ColoursDelta coloursDelta = (ColoursDelta) delta;

		List<Pair<Query, Update>> updateOperations = new ArrayList<>();

		List<Pair<Query, Update>> operationsToUpdateChangedColours = createColourSettingOperations(coloursDelta.getColoursChanged());
		updateOperations.addAll(operationsToUpdateChangedColours);

		List<Pair<Query, Update>> operationsToSetNewColours = createColourSettingOperations(coloursDelta.getColoursAdded());
		updateOperations.addAll(operationsToSetNewColours);

		List<Pair<Query, Update>> operationsToUnsetRemovedColours = createColourUnsettingOperations(coloursDelta.getColoursRemoved());
		updateOperations.addAll(operationsToUnsetRemovedColours);

		logger.debug("Update operations: " + updateOperations);

		return updateOperations;
	}

	private List<Pair<Query, Update>> createColourSettingOperations(Map<String, Colour> colours) {
		return colours.entrySet().stream().map(entry -> createColourSettingOperation(entry.getKey(), entry.getValue())).collect(toList());
	}

	private Pair<Query, Update> createColourSettingOperation(String colourCode, Colour colour) {
		Query query = getQueryToFindColour(colourCode);
		Update update = createDescriptionsUpdateOperation(getDescriptionsAsBson(colour.getDescriptions()));
		return Pair.of(query, update);
	}

	private List<Pair<Query, Update>> createColourUnsettingOperations(Map<String, Colour> colours) {
		return colours.entrySet().stream().map(entry -> createColourUnsettingOperation(entry.getKey())).collect(toList());
	}

	private Pair<Query, Update> createColourUnsettingOperation(String colourCode) {
		Query query = getQueryToFindColour(colourCode);
		Update update = createDescriptionsUpdateOperation(getUndefinedDescriptionsAsBson());
		return Pair.of(query, update);
	}

	private Query getQueryToFindColour(String colourCode) {
		Criteria criteria = new Criteria(COLOURS_FIELD).elemMatch(new Criteria(COLOUR_CODE_FIELD).is(colourCode).and(COLOUR_CHART_FIELD).is(MANDS.name()));
		return new Query().addCriteria(criteria);
	}

	private Update createDescriptionsUpdateOperation(BsonArray descriptions) {
		return new Update().set(COLOUR_DESCRIPTIONS_UPDATE_PATH, descriptions);
	}

	private BsonArray getDescriptionsAsBson(List<ColourDescription> colourDescriptions) {

		List<BsonDocument> bsonDescriptions = colourDescriptions
				.stream()
				.map(desc -> getDescriptionAsBson(desc.getDescription(), desc.getLanguage()))
				.collect(toList());

		return new BsonArray(bsonDescriptions);
	}

	private BsonDocument getDescriptionAsBson(String descriptionText, String language) {
		return new BsonDocument()
				.append(DESCRIPTION_FIELD, new BsonString(descriptionText))
				.append(LANGUAGE_FIELD, new BsonString(language));
	}

	private BsonArray getUndefinedDescriptionsAsBson() {
		return new BsonArray(asList(getDescriptionAsBson(LoggingConstants.STRING_NOT_DEFINED, ReferenceDataConstants.LANGUAGE_EN)));
	}

}
