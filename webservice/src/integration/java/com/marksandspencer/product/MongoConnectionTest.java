package com.marksandspencer.product;

import com.marksandspencer.product.repository.ProductRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;


import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Created by b8605521 on 14/02/2017.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("dev")
@DirtiesContext
public class MongoConnectionTest {

	@Autowired
	private ProductRepository repo;

	@Test
	public void testConnection() {
		//TODO Not an ideal health check. Try to find a more robust way or consider removing the test.
		//Fails with Exception in case of broken connection, simply passes otherwise. Can be slow, due to timeouts, in case of broken connection.
		assertThat(repo.count(), greaterThanOrEqualTo(0L));
	}
}
