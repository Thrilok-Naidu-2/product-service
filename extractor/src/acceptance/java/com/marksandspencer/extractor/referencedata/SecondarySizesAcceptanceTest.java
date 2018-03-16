package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.repository.SecondarySizeRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class SecondarySizesAcceptanceTest extends AbstractReferenceDataAcceptanceTest<SecondarySizeCategory> {

    private static final String I0022_SECONDARY_SIZE = "referencedata/I022-size2.xml";

    @Autowired
    private SecondarySizeRepository secondarySizeRepository;

    @Override
    protected MongoRepository<SecondarySizeCategory, String> getRepository() {
        return secondarySizeRepository;
    }

    @Override
    protected Class<SecondarySizeCategory[]> getResultArrayClass() {
        return SecondarySizeCategory[].class;
    }

    @Test
    public void processSecondarySize() throws Exception {
        sendAndProcess(I0022_SECONDARY_SIZE);
    }

}

