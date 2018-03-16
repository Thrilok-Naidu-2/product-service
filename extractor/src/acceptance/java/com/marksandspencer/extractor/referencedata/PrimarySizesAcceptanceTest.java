package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class PrimarySizesAcceptanceTest extends AbstractReferenceDataAcceptanceTest<PrimarySizeCategory> {

    private static final String I0022_PRIMARY_SIZE = "referencedata/I022-size1.xml";

    @Autowired
    private PrimarySizeRepository primarySizeRepository;

    @Override
    protected MongoRepository<PrimarySizeCategory, String> getRepository() {
        return primarySizeRepository;
    }

    @Override
    protected Class<PrimarySizeCategory[]> getResultArrayClass() {
        return PrimarySizeCategory[].class;
    }

    @Test
    public void processPrimarySize() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE);
    }

}

