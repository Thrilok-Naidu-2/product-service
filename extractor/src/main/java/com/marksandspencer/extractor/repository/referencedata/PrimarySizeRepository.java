package com.marksandspencer.extractor.repository.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrimarySizeRepository extends MongoRepository<PrimarySizeCategory, String> {
    PrimarySizeCategory findTopByOrderByLastUpdated();
}
