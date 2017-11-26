package com.marksandspencer.extractor.repository;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.io.IOException;

public class ProductRepositoryImpl implements ProductRepositoryValidation {

	private final MongoTemplate mongoTemplate;

	private final String schemaPath = "/contract/raml/responses/product.schema.json";

	@Autowired
	public ProductRepositoryImpl(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public Product saveWithValidation(final Product product) {
		try {
			final ProcessingReport report = getJsonValidationReport(schemaPath, product);
			System.out.println(report.toString());
			if (report.isSuccess()) {
				mongoTemplate.save(product);
			} else {
				System.out.println(report.toString());
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return product;
	}

	private ProcessingReport getJsonValidationReport(final String schemaPath, final Product product) throws IOException {
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromResource(schemaPath);
		System.out.println(schema.at("/properties/product").toString());
		final JsonNode node = mapper.valueToTree(product);
		System.out.println(node.toString());
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema.at("/properties/product"), node, true);
	}
}
