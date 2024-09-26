package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component("ProductSecondarySizesBulkUpdater")
public class ProductSecondarySizesBulkUpdater extends AbstractProductSizesBulkUpdater implements ProductSecondarySizesUpdater {

    private static final String SIZE_RANGE_PATH = "legacySize.secondarySizeRange";

    private static final String SIZE_INDEX_PATH = "legacySize.secondarySizeIndex";

    private static final String SIZE_DESCRIPTION_PATH = "size.secondarySizeDesc";

    private static final String SIZE_POSITION_PATH = "size.secondarySizePosition";

    @Autowired
    public ProductSecondarySizesBulkUpdater(final MongoTemplate mongoTemplate) {
        super(mongoTemplate, SIZE_RANGE_PATH, SIZE_INDEX_PATH, SIZE_DESCRIPTION_PATH, SIZE_POSITION_PATH);
    }

    @Override
    public void updateProductSecondarySizes(SizesDelta delta) {
        updateProductAttributes(delta, "secondary size");
    }

    @Override
    protected String getNotDefinedDescriptionValue() {
        return null;
    }

    @Override
    protected Integer getNotDefinedPositionValue() {
        return null;
    }
}
