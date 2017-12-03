package com.marksandspencer.helper.product;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchema;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.marksandspencer.extractor.domain.persistence.Product;

import java.io.IOException;


public class ValidationJsonUtils {

	public static String productUri = "resource:/contract/raml/responses/product.schema.json#/properties/product";

	public static ProcessingReport getJsonValidationReport(final Product product) throws IOException, ProcessingException {
		// Create json tree from the product object
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode node = mapper.valueToTree(product);

		// Create json schema using product schema
		final JsonSchemaFactory factory = JsonSchemaFactory.byDefault();
		final JsonSchema schema = factory.getJsonSchema(productUri);
		System.out.println(node);
		System.out.println(schema);
		System.out.println(schema.validateUnchecked(node, true));
		return schema.validateUnchecked(node, true);
	}
}
