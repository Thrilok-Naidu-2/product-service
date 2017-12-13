package com.marksandspencer.extractor.repository;


import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.io.IOException;

public class ProductRepositoryImpl implements ProductRepositoryValidation {

	private final MongoTemplate mongoTemplate;

	@Autowired
	ValidationJsonUtils validationJsonUtils;

	@Autowired
	public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public Product saveWithValidation(final Product product) {
		try {
			final ProcessingReport report = validationJsonUtils.getJsonValidationReport(product);
			if (report.isSuccess()) {
				mongoTemplate.save(product);
			} else {
				// This failed validation! Log something here.
				System.out.println(report.toString());
			}
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ProcessingException e) {
			// This failed while processing. Log something here.
			e.printStackTrace();
		}
		return product;
	}


}
