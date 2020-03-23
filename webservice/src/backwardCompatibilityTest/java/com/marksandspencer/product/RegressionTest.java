package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseBodyDifference;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseDifference;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;

import static com.marksandspencer.utils.backwardcompatibility.compare.ResponseDiffUtil.compareResponses;
import static com.marksandspencer.utils.string.StringUtil.isNullOrEmpty;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
public class RegressionTest {

    private static final String GET_ALL_PRODUCTS_OPERATION="/api/products/v1/listing";

    private static final String GET_PRODUCT_BY_PRODUCTID_OPERATION="/api/products/v1/id/{productId}";

    private static final String GET_BILLOFMATERIAL_BY_PRODUCTID_OPERATION="/api/products/v1/bom/id/{productId}";

    private static final String GET_PRODUCTS_BY_BOMID_OPERATION="/api/products/v1/details/bom/{bomId}";

    private static final String GET_PRODUCTS_BY_SEARCH_PRODUCTS_OPERATION="/api/products/v1/search";

    private static final String POST_GROUPING_BY_HIERARCHY_OPERATION="/api/products/v1/grouping/items";

    private static final String POST_LISTING_BY_HIERARCHY_OPERATION="/api/products/v1/listing/items";

    private static final String POST_GROUPING_OPERATION="/api/products/v1/grouping/strokes";

    private static final String POST_LISTING_BY_STROKE_NUMBER_OPERATION="/api/products/v1/listing/strokes";

    private static final String GET_PRODUCT_BY_BARCODE_AND_STATUS_OPERATION="/api/products/v1/details";

    private static final String POST_BY_PRODUCT_IDS_OPERATION="/api/products/v1/ids";

    private static final String POST_PRODUCT_BY_HIERARCHYLEVEL_OPERATION="/api/products/v1/details/hierarchyLevel8Values";

    private static final String POST_PRODUCTS_BY_BARCODE_OPERATION="/api/products/v1/details/barcodes";

    private static final String GET_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION="/api/products/v1/context/supplychain/id/{productId}";

    private static final String POST_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION="/api/products/v1/context/supplychain/ids";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;

    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = productConfig.getEndpoint() + ":" + port;
    }


}


