package com.marksandspencer.dataextract;


import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.dataextract.domain.Product;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collection;

import static com.marksandspencer.utils.files.FileUtils.getJsonFromFile;
import static io.restassured.RestAssured.given;

public class FoodsDeltaExtractIntegrationTest extends AbstractProductExtractIntegrationTest {

    private static final String EXTRACT_NAME = "foodproductdelta";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/foods/delta";

    private static final String VALID_PARAM = "?updatedSince=2019-08-04T12:00:00.000Z&applicationName=test";

    private static final String INVALID_PARAM = "?updatedSince=2019-08-04&applicationName=test";

    private static final String APPLICATION_NAME_MISSING_PARAM = "?updatedSince=2019-08-04T12:00:00.000Z";

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH + VALID_PARAM;
    }

    @Override
    protected JsonNode getExpectedExtractContent() {
        return getJsonFromFile("food_product_extract.json");
    }

    @Override
    protected Collection<Product> getExpectedProducts() {
        return allElementsOf(foodProducts);
    }

    @Test
    public void shouldGetBadRequestResponseForInvalidDateFormat() {
        System.out.println(getBaseUrl() + DATA_EXTRACT_PATH + INVALID_PARAM);
        given().urlEncodingEnabled(false).when()
                .get(getBaseUrl() + DATA_EXTRACT_PATH + INVALID_PARAM + INVALID_PARAM)
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void shouldGetBadRequestResponseForFutureDateSearch() {
        String futureDate = DateTimeFormatter.ISO_INSTANT.format(Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MILLIS));
        given().urlEncodingEnabled(false).when()
                .get(getBaseUrl() + DATA_EXTRACT_PATH + "?updatedSince=" + futureDate)
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void shouldReturnBadRequestForApplicationNameMissing() {
        System.out.println(getBaseUrl() + DATA_EXTRACT_PATH + APPLICATION_NAME_MISSING_PARAM);
        given().urlEncodingEnabled(false).when()
                .get(getBaseUrl() + DATA_EXTRACT_PATH + APPLICATION_NAME_MISSING_PARAM)
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void shouldReturnStatusOkForApplicationNamePresent() {
        System.out.println(getBaseUrl() + DATA_EXTRACT_PATH + VALID_PARAM);
        given().urlEncodingEnabled(false).when()
                .get(getBaseUrl() + DATA_EXTRACT_PATH + VALID_PARAM)
                .then()
                .statusCode(HttpStatus.SC_OK);
    }

}

