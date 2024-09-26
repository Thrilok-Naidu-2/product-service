package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.data.util.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.marksandspencer.extractor.domain.persistence.ProductEnums.ColourChart.MANDS;
import static java.lang.Integer.parseInt;
import static java.util.List.of;
import static java.util.stream.Collectors.toList;

public class BulkUpdateQueryCreator {

    private static final String COLOURS_FIELD = "colours";

    private static final String COLOUR_CODE_FIELD = "code";

    private static final String COLOUR_CHART_FIELD = "chart";

    private static final String COLOUR_DESCRIPTIONS_FIELD = "descriptions";

    private static final String COLOUR_DESCRIPTIONS_UPDATE_PATH = COLOURS_FIELD + ".$." + COLOUR_DESCRIPTIONS_FIELD;

    private static final String DESCRIPTION_FIELD = "description";

    private static final String LANGUAGE_FIELD = "language";


    public static List<Pair<Query, UpdateDefinition>> createPrimarySizesBulkUpdateQuery(ReferenceDataDelta delta, String sizeRangePath, String sizeIndexPath, String sizeDescriptionPath, String sizePositionPath) {
        SizesDelta sizesDelta = (SizesDelta) delta;
        List<Pair<Query, UpdateDefinition>> operationsToSetNewSizes = createSizeSettingOperations(sizesDelta.getSizesAdded(), sizeRangePath, sizeIndexPath, sizeDescriptionPath, sizePositionPath);
        return new ArrayList<>(operationsToSetNewSizes);
    }

    private static List<Pair<Query, UpdateDefinition>> createSizeSettingOperations(Map<SizeLookupKey, Size> sizes, String sizeRangePath, String sizeIndexPath, String sizeDescriptionPath, String sizePositionPath) {
        List<Pair<Query, UpdateDefinition>> list = new ArrayList<>();
        for (Map.Entry<SizeLookupKey, Size> entry : sizes.entrySet()) {
            Pair<Query, UpdateDefinition> sizeSettingOperation = createSizeSettingOperation(entry.getKey(), entry.getValue(), sizeRangePath, sizeIndexPath, sizeDescriptionPath, sizePositionPath);
            list.add(sizeSettingOperation);
        }
        return list;
    }

    private static Pair<Query, UpdateDefinition> createSizeSettingOperation(SizeLookupKey sizeKey, Size size, String sizeRangePath, String sizeIndexPath, String sizeDescriptionPath, String sizePositionPath) {
        Query query = getQueryToFindSize(sizeKey, sizeRangePath, sizeIndexPath);
        Update update = createSizeUpdateOperation(size, sizeDescriptionPath, sizePositionPath);
        return Pair.of(query, update);
    }

    private static Query getQueryToFindSize(SizeLookupKey sizeKey, String sizeRangePath, String sizeIndexPath) {
        Criteria criteria = new Criteria(sizeRangePath).is(sizeKey.getRangeCode()).and(sizeIndexPath).is(getIndex(sizeKey));
        return new Query().addCriteria(criteria);
    }

    private static Update createSizeUpdateOperation(Size size, String sizeDescriptionPath, String sizePositionPath) {
        return createSizeUpdateOperation(getDescription(size), getPosition(size), sizeDescriptionPath, sizePositionPath);
    }

    private static Update createSizeUpdateOperation(String description, Integer position, String sizeDescriptionPath, String sizePositionPath) {
        return new Update().set(sizeDescriptionPath, description).set(sizePositionPath, position);
    }

    private static int getIndex(SizeLookupKey sizeKey) {
        //It is expected that getSizeIndex is always padded integer at this stage therefore there is no error handling for potential parsing exceptions
        return parseInt(sizeKey.getSizeIndex());
    }

    private static String getDescription(Size size) {
        //size.getDescriptions() cannot be null here
        //Size should have only English descriptions here. If those will not be filtered out at a previous stage in the future, they need to be filtered here
        List<String> englishDescriptions = size.getDescriptions().stream()
                .map(SizeDescription::getDescription)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(toList());

        if (englishDescriptions.isEmpty()) {
            return "NOT_DEFINED";
        }

        return englishDescriptions.get(0);
    }

    private static Integer getPosition(Size size) {
        try {
            return Integer.parseInt(size.getPosition());
        } catch (NumberFormatException nfe) {
            return -1;
        }
    }

    public static List<Pair<Query, UpdateDefinition>> createColoursBulkUpdateQueryList(String... colourCodes) {
        return Arrays.stream(colourCodes).map(BulkUpdateQueryCreator::createColoursBulkUpdateQuery).collect(Collectors.toList());
    }

    public static Pair<Query, UpdateDefinition> createColoursBulkUpdateQuery(String colourCode) {
        Criteria criteria = new Criteria(COLOURS_FIELD).elemMatch(new Criteria(COLOUR_CODE_FIELD).is(colourCode).and(COLOUR_CHART_FIELD).is(MANDS.value()));
        Query query = new Query().addCriteria(criteria);
        Update update = createDescriptionsUpdateOperation(createUndefinedDescriptionDocument());
        return Pair.of(query, update);
    }

    private static Update createDescriptionsUpdateOperation(List<DBObject> descriptions) {
        return new Update().set(COLOUR_DESCRIPTIONS_UPDATE_PATH, descriptions);
    }

    private static DBObject createDescriptionDocument() {
        return new BasicDBObject()
                .append(DESCRIPTION_FIELD, LoggingConstants.STRING_NOT_DEFINED)
                .append(LANGUAGE_FIELD, ReferenceDataConstants.LANGUAGE_EN);
    }

    private static List<DBObject> createUndefinedDescriptionDocument() {
        return of(createDescriptionDocument());
    }

}


