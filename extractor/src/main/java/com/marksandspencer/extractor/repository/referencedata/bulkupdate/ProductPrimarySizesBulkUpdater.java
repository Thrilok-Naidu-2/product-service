package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.utils.logging.LoggingConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component("ProductPrimarySizesBulkUpdater")
public class ProductPrimarySizesBulkUpdater extends AbstractProductSizesBulkUpdater implements ProductPrimarySizesUpdater {

    private static final String SIZE_RANGE_PATH = "legacySize.primarySizeRange";

    private static final String SIZE_INDEX_PATH = "legacySize.primarySizeIndex";

    private static final String SIZE_DESCRIPTION_PATH = "size.primarySizeDesc";

    private static final String SIZE_POSITION_PATH = "size.primarySizePosition";

    @Autowired
    public ProductPrimarySizesBulkUpdater(final MongoTemplate mongoTemplate) {
        super(mongoTemplate, SIZE_RANGE_PATH, SIZE_INDEX_PATH, SIZE_DESCRIPTION_PATH, SIZE_POSITION_PATH);
    }

    @Override
    public void updateProductPrimarySizes(SizesDelta delta) {
        updateProductAttributes(delta, "primary size");
    }

    @Override
    protected String getNotDefinedDescriptionValue() {
        return LoggingConstants.STRING_NOT_DEFINED;
    }

    @Override
    protected Integer getNotDefinedPositionValue() {
        return LoggingConstants.INT_NOT_DEFINED;
    }
}
