package com.marksandspencer.extractor.repository.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SecondarySizeRepository extends MongoRepository<SecondarySizeCategory, String> {
    SecondarySizeCategory findTopByOrderByLastUpdated();
}
