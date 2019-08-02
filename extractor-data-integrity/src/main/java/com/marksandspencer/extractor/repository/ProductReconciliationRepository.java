package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductReconciliation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ProductReconciliationRepository extends MongoRepository<ProductReconciliation, String> {
	@Query(fields = "{'_id':1}")
	List<ProductReconciliation> findByIdocNumberIn(List<String> ids);

	List<ProductReconciliation> findAllByIdocNumberIn(List<String> ids);
}
