package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ProductRepoTest {

	@Autowired
	ProductRepository productRepository;

	@Test
	public void saveWhenValidFields() {
		long count = productRepository.count();
		Product product = new Product();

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
