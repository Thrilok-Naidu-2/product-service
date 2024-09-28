package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.data.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.lang.Integer.parseInt;
import static java.util.stream.Collectors.toList;

public abstract class AbstractProductSizesBulkUpdater extends AbstractProductAttributeBulkUpdater {

    private final String sizeRangePath;

    private final String sizeIndexPath;

    private final String sizeDescriptionPath;

    private final String sizePositionPath;

    protected abstract String getNotDefinedDescriptionValue();

    protected abstract Integer getNotDefinedPositionValue();

    protected AbstractProductSizesBulkUpdater(final MongoTemplate mongoTemplate, final String sizeRangePath, final String sizeIndexPath, final String sizeDescriptionPath, final String sizePositionPath) {
        super(mongoTemplate);
        this.sizeRangePath = sizeRangePath;
        this.sizeIndexPath = sizeIndexPath;
        this.sizeDescriptionPath = sizeDescriptionPath;
        this.sizePositionPath = sizePositionPath;
    }

    @Override
    public List<Pair<Query, UpdateDefinition>> createUpdateOperations(ReferenceDataDelta delta) {
        SizesDelta sizesDelta = (SizesDelta) delta;

        List<Pair<Query, UpdateDefinition>> updateOperations = new ArrayList<>();

        List<Pair<Query, UpdateDefinition>> operationsToUpdateChangedSizes = createSizeSettingOperations(sizesDelta.getSizesChanged());
        updateOperations.addAll(operationsToUpdateChangedSizes);

        List<Pair<Query, UpdateDefinition>> operationsToSetNewSizes = createSizeSettingOperations(sizesDelta.getSizesAdded());
        updateOperations.addAll(operationsToSetNewSizes);

        List<Pair<Query, UpdateDefinition>> operationsToUnsetRemovedSizes = createSizeUnsettingOperations(sizesDelta.getSizesRemoved());
        updateOperations.addAll(operationsToUnsetRemovedSizes);

        logger.debug("Update operations: " + updateOperations);

        return updateOperations;
    }

    private List<Pair<Query, UpdateDefinition>> createSizeSettingOperations(Map<SizeLookupKey, Size> sizes) {
        return sizes.entrySet().stream().map(entry -> createSizeSettingOperation(entry.getKey(), entry.getValue())).collect(toList());
    }

    private Pair<Query, UpdateDefinition> createSizeSettingOperation(SizeLookupKey sizeKey, Size size) {
        Query query = getQueryToFindSize(sizeKey);
        Update update = createSizeUpdateOperation(size);
        return Pair.of(query, update);
    }

    private List<Pair<Query, UpdateDefinition>> createSizeUnsettingOperations(Map<SizeLookupKey, Size> sizes) {
        return sizes.entrySet().stream().map(entry -> createSizeUnsettingOperation(entry.getKey())).collect(toList());
    }

    private Pair<Query, UpdateDefinition> createSizeUnsettingOperation(SizeLookupKey sizeKey) {
        Query query = getQueryToFindSize(sizeKey);
        Update update = createSizeUpdateOperation(getNotDefinedDescriptionValue(), getNotDefinedPositionValue());
        return Pair.of(query, update);
    }

    private Query getQueryToFindSize(SizeLookupKey sizeKey) {
        Criteria criteria = new Criteria(sizeRangePath).is(sizeKey.getRangeCode()).and(sizeIndexPath).is(getIndex(sizeKey));
        return new Query().addCriteria(criteria);
    }

    private Update createSizeUpdateOperation(Size size) {
        return createSizeUpdateOperation(getDescription(size), getPosition(size));
    }

    private Update createSizeUpdateOperation(String description, Integer position) {
        return new Update().set(sizeDescriptionPath, description).set(sizePositionPath, position);
    }

    private int getIndex(SizeLookupKey sizeKey) {
        //It is expected that getSizeIndex is always padded integer at this stage therefore there is no error handling for potential parsing exceptions
        return parseInt(sizeKey.getSizeIndex());
    }

    private String getDescription(Size size) {
        //size.getDescriptions() cannot be null here
        //Size should have only English descriptions here. If those will not be filtered out at a previous stage in the future, they need to be filtered here
        List<String> englishDescriptions = size.getDescriptions().stream()
                .map(description -> description.getDescription())
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(toList());

        if (englishDescriptions.size() < 1) {
            logger.info("No English description was found for size: {}", size);
            return getNotDefinedDescriptionValue();
        }

        if (englishDescriptions.size() > 1) {
            logger.info("More than one English description was found for size: {}", size);
        }

        return englishDescriptions.get(0);
    }

    private Integer getPosition(Size size) {
        try {
            return Integer.parseInt(size.getPosition());
        } catch (NumberFormatException nfe) {
            logger.info("Position is not a valid integer string for size: {}", size);
            return getNotDefinedPositionValue();
        }
    }

}
