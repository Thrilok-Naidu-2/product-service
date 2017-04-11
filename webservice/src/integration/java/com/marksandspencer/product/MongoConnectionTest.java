package com.marksandspencer.product;

import com.marksandspencer.product.repository.ProductRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import static org.junit.Assert.assertNotEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Created by b8605521 on 14/02/2017.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class MongoConnectionTest {

	@Resource
	private ProductRepository repo;

	@Test
	public void testConnection() {
		assertNotEquals("Checking that there is at least one document in the collection", 0, repo.findAll().size());
		// final RegisteredService doc = repo.findByName("test-service");
		// assertTrue("test service for testing purposes".equals(doc.getDescription()));
	}
}
