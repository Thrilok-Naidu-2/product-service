package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.hamcrest.CoreMatchers;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("dev")
public class ExtractIntegrationTest {

    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost:";

    private String extractServiceUri = "/api/product/v1/extractdata";

    @Autowired
    private DataExtractService dataExtractService;

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private ProductRepository productRepository;

    final Product product = new Product();

    @Before
    public void setup() {
        product.setProductId("Test001");
        product.setProductDescription("TestDescription");
        product.setProductCategory("TestCategory");
        product.setCreatedTimestamp("2014-01-22T14:56:59.301Z");
        product.setCreatedOn("2014-01-22T14:56:59.301Z");
        product.setLastChange("2014-01-22T14:56:59.301Z");

        productRepository.save(product);

    }


    @Test
    public void extractionStarted() throws InterruptedException {
        final String path = baseUrl + port + extractServiceUri;
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName("product");
        if (dataExtractStatus != null) {
            dataExtractStatus.setExtractTime(Instant.now().minus(9, ChronoUnit.HOURS));
            dataExtractStatusRepository.save(dataExtractStatus);
        }
        given().when().get(path).then().body(CoreMatchers.containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE)).statusCode(201);
    }

    @Test
    public void downloadExtract() throws UnsupportedEncodingException, InterruptedException {
        final String path = baseUrl + port + extractServiceUri;
        final List<Product> productList = dataExtractService.getProductListing();
        final String sasUri = given().when().get(path).then().extract().response().asString();
        final String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");
        final String blobContent = given().when().get(decodedSasUri).then().extract().asString();
        System.out.println(blobContent);
        Assert.assertTrue(blobContent.contains(productList.get(0).getProductId()));
    }


    @Test
    public void checkDownloadExtractContent() throws UnsupportedEncodingException, InterruptedException {
        final String path = baseUrl + port + extractServiceUri;
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName("product");
        dataExtractStatus.setExtractTime(Instant.now().minus(9, ChronoUnit.HOURS));
        dataExtractStatusRepository.save(dataExtractStatus);

        given().when().get(path).then().body(CoreMatchers.containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE)).statusCode(201);
        Thread.sleep(100);

        final String sasUri = given().when().get(path).then().extract().response().asString();
        final String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");
        final String blobContent = given().when().get(decodedSasUri).then().extract().asString();
        System.out.println(blobContent);
        Assert.assertTrue(blobContent.contains(product.getProductId()));
    }

    @After
    public void teardown() {
        productRepository.delete(product.getProductId());
    }

}
