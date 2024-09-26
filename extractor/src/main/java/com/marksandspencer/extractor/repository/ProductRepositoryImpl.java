package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductColoursUpdater;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductPrimarySizesUpdater;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductReferenceDataUpdater;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductSecondarySizesUpdater;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

public class ProductRepositoryImpl implements ProductReferenceDataUpdater {

    private final ProductColoursUpdater productColoursUpdater;

    private final ProductPrimarySizesUpdater productPrimarySizesUpdater;

    private final ProductSecondarySizesUpdater productSecondarySizesUpdater;

    @Autowired
    public ProductRepositoryImpl(
            final @Qualifier("ProductColoursBulkUpdater") ProductColoursUpdater productColoursUpdater,
            final @Qualifier("ProductPrimarySizesBulkUpdater") ProductPrimarySizesUpdater productPrimarySizesUpdater,
            final @Qualifier("ProductSecondarySizesBulkUpdater") ProductSecondarySizesUpdater productSecondarySizesUpdater) {
        this.productColoursUpdater = productColoursUpdater;
        this.productPrimarySizesUpdater = productPrimarySizesUpdater;
        this.productSecondarySizesUpdater = productSecondarySizesUpdater;
    }

    @Override
    public void updateProductColours(final ColoursDelta delta) {
        productColoursUpdater.updateProductColours(delta);
    }

    @Override
    public void updateProductPrimarySizes(final SizesDelta delta) {
        productPrimarySizesUpdater.updateProductPrimarySizes(delta);
    }

    @Override
    public void updateProductSecondarySizes(final SizesDelta delta) {
        productSecondarySizesUpdater.updateProductSecondarySizes(delta);
    }
}
