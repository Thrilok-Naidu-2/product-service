package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * This class uses embedded mongo.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("local")
public class ProductRepoTest {

	@Autowired
	private ProductRepository productRepository;

	@After
	public void tearDown() {
		productRepository.deleteAll();
	}

	@Test
	public void saveWhenValidFields() {
		long count = productRepository.count();
		Product product = getAllRequiredFieldsProduct();

		productRepository.saveWithValidation(product);
		assertEquals(count + 1, productRepository.count());
	}

	@Test
	public void cannotSaveProductWithNullProductId() {
		long count = productRepository.count();
		Product product = getAllRequiredFieldsProduct();
		product.setProductId(null);

		productRepository.saveWithValidation(product);
		assertEquals(count, productRepository.count());
	}

	@Test
	public void cannotSaveProductWithNoTextDesc() {
		long count = productRepository.count();
		Product product = getAllRequiredFieldsProduct();
		product.getProductDescriptions().get(0).setTextLanguage(null);

		productRepository.saveWithValidation(product);
		assertEquals(count, productRepository.count());
	}

	private Product getAllRequiredFieldsProduct() {
		return ProductFactory.getProduct_001();
	}
}
