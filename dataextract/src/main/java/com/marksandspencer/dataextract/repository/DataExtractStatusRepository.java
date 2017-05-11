package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Created by b8569616_Sachin_Shetty on 21/04/2017.
 */

@Repository
public interface DataExtractStatusRepository extends MongoRepository<DataExtractStatus, String> {

    DataExtractStatus findByExtractName(String extractName);

}
