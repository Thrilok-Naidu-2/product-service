package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.MongoConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import com.marksandspencer.stack.domain.ProductPackPlaceholder;
import com.marksandspencer.stack.domain.ProductPlaceholder;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.ProductPackRespository;
import com.marksandspencer.stack.repository.ProductRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit4.SpringRunner;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.stack.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.FileUtils.serialize;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class})
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String EXPECTED_RESULT_PACK_JSON_FILENAME = "expected_result_packs.json";


    private static final String MESSAGE_XML_FILENAME = "sample-product.xml";

    private static final String FIELD_ID = "productId";

    private static final String PATH_BASE = "/api/products/v1/";

    private static final String PATH_ID = "id/";

    private static final String PACK_PATH_ID = "/api/packs/v1/details";

    private static final String PACK_ID = "packId";

    private static final int POLLING_INTERVAL_MS = 1000;

    @Value("${wait.time}")
    private int waitTime;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductPackRespository productPackRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedId;

    private Document document;

    private HttpResponse response;

    private String expectedPackId;

    @Before
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @After
    public void tearDown() {
        productRepository.delete(expectedId);

        productPackRepository.delete(expectedPackId);
    }

    @Test
    public void shouldGetProductWhenMessageIsPushedToMQ() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ();
        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    @Test
    public void shouldGetProductPackWhenMessageIsPushedToMQ() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectPackFromFile(EXPECTED_RESULT_PACK_JSON_FILENAME);

        assertExpectedPackNotInDatabase();

        sendToMQ();
        pollRequests(PACK_PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getProductId();
    }

    private void expectPackFromFile(final String fileName){
        expectFromFile(fileName);
        expectedPackId = getPackId();
    }
    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void sendToMQ() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate.send(session -> session.createTextMessage(message));
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);

        System.out.println("Asleep");
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        System.out.println("Awake");
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private boolean isSuccessfulResponse() {
        return response != null && isResponseStatusSuccess();
    }

    private String getProductId() {
        return expected.get(FIELD_ID).asText();
    }

    private void sendRequest(final String path) throws AuthenticationException, IOException {
        response = httpUtils.sendRequest(baseApiPath + path);
    }

    private void assertExpectedNotInDatabase() {
        final ProductPlaceholder product = productRepository.findOne(expectedId);
        if (product != null) {
            System.out.println("WARNING: Product '" + product.getProductId() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            productRepository.delete(expectedId);
        }
    }

    private void assertResponseAsExpected() throws IOException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws IOException {
        final JsonNode json = getJsonFromHttpResponse(response);
        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expected.toString(), json.toString(), JSONCompareMode.NON_EXTENSIBLE);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

    private String getPackId() {
        return expected.get(PACK_ID).asText();
    }

    private void assertExpectedPackNotInDatabase() {
        final ProductPackPlaceholder pack = productPackRepository.findOne(expectedPackId);
        if (pack != null) {
            System.out.println("WARNING: Product Pack ID '" + pack.getPackId() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            productPackRepository.delete(expectedPackId);
        }
    }
}