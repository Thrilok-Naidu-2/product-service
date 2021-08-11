package com.marksandspencer.dataextract;

//import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
//import com.marksandspencer.test.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.InputStreamReader;
import java.io.ByteArrayInputStream;
import java.io.BufferedReader;
import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
//import java.util.List;
//import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static org.assertj.core.api.Assertions.fail;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.Mockito.atLeastOnce;
//import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = { "security.basic.enabled = false"})
@DirtiesContext
@ActiveProfiles("integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseParallelDataExtractIntegrationTest {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @LocalServerPort
    protected int port;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    protected ParallelDataExtractUtils parallelDataExtractUtils;

    @Autowired
    protected DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    Appender<ILoggingEvent> appender;

    @Captor
    ArgumentCaptor<ILoggingEvent> captor;

    protected abstract String getExtractName();

    protected abstract String getExtractPath();

    protected abstract String getExtractContentSchemaJson();

    protected abstract void createTestEntities();

    protected abstract void deleteTestEntities();

    protected abstract int getEstimatedTimeToCreateInSec();

    protected abstract int getExtractInterval();

    protected abstract void assertJsonContentValues(ValidatableResponse blobContent);

    protected abstract void assertZippedJsonContentValues(String content) throws IOException;

    private String baseUrl = "http://localhost:";

    private static final String BLOB_NAME = "productSupplyChain.json";

    private static final String ZIPPED_BLOB_NAME = "productSupplyChain.json.gz";

    protected static final int HTTP_CODE_OK = 200;

    protected static final int HTTP_CODE_CREATED = 201;

    protected static final int HTTP_CODE_ACCEPTED = 202;

    protected static final String STATUS_FIELD = "status";

    private static final String RESOURCE_URL_FIELD = "resourceUrl";

    private static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    protected static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-inprogress-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    @BeforeEach
    public void setup() {
        //setAuthentication();
        buildTestFixture();
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.addAppender(appender);
    }

    @AfterEach
    public void teardown() {
        clearUpTestFixure();
    }

   /* @Test
    public void shouldStartExtractionWhenFirstExtract() {
        givenFirstExtract();
        sendExtractRequestAndAssertStartedResponse();
        //Not to effect the subsequent tests
        waitForCompletion();
    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();
        sendExtractRequestAndAssertStartedResponse();
        waitForCompletion();
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();
        sendExtractRequestAndAssertInProgressResponse();
    } */

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        givenFirstExtract();
        startExtraction();
        waitForCompletion();
        sendExtractRequestAndAssertCompletedResponse();
    }

    /*@Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        givenFirstExtract();
        startExtraction();
        waitForCompletion();
        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();
        final String sasUri = getSasUri(completedMessage);

        final ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getExtractContentSchemaJson()));
        assertJsonContentValues(blobContent);
        try {
            TimeUnit.SECONDS.sleep(200);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        final String expectedWarning = "DataExtract pods is Running";
        Assertions.assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.INFO.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(expectedWarning::equals)
        );
    }

    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
        givenFirstExtract();
        startExtraction();
        waitForCompletion();
        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();
        final String zippedSasUri = getZippedSasUri(completedMessage);
        Response response =
                when()
                        .get(zippedSasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK)
                        .extract()
                        .response();
        final String content = extractUnZipValidateAndAssertContentWithSchema(response);
        assertZippedJsonContentValues(content);
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        assertTrue(validationResults.isEmpty());
    } */

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    protected void buildTestFixture() {
        createTestEntities();
        ensureStatusEmpty();
    }

    protected void clearUpTestFixure() {
        deleteTestEntities();
        ensureStatusEmpty();
    }

    protected String getSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_FIELD);
        return URLDecoder.decode(sasUri, "UTF-8");
    }

    protected String getZippedSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(ZIPPED_RESOURCE_URL_FIELD);
        return URLDecoder.decode(sasUri, "UTF-8");
    }

    protected void givenFirstExtract() {
        ensureStatusEmpty();
    }

    protected void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    protected void ensureStatusEmpty() {
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.deleteById(dataExtractStatus.getId());
        }
    }

    protected String getBaseUrl() {
        return baseUrl;
    }

    protected String getPath() {
        String path = getBaseUrl() + port + getExtractPath();
        return path;
    }

    protected void sendExtractRequestAndAssertStartedResponse() {
        final ValidatableResponse body =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()));
    }

    protected void sendExtractRequestAndAssertInProgressResponse() {
        final ValidatableResponse body =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(IN_PROGRESS.name()));
    }

    protected ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        final ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()));
        return completedMessage;
    }

    protected void waitForCompletion() {
        int estimatedTimeToCreateInSec = getEstimatedTimeToCreateInSec();
        Instant start = getCurrentTime();
        int waitingTimeInsSec = 1800 * 3;
        Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            try {
                Thread.sleep( 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }

            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    private String extractUnZipValidateAndAssertContentWithSchema(Response response) throws IndexOutOfBoundsException, IOException {
        byte[] contentAsByte = response.asByteArray();
        String content = "";
        try (
                GZIPInputStream gzis = new GZIPInputStream(new ByteArrayInputStream(contentAsByte));
                InputStreamReader reader = new InputStreamReader(gzis);
                BufferedReader in = new BufferedReader(reader)
        ) {
            String read;
            while ((read = in.readLine()) != null) {
                content = content + read;
            }
        }
        JsonSchemaValidator jsonSchemaValidator = JsonSchemaValidator.matchesJsonSchemaInClasspath(getExtractContentSchemaJson());
        assertTrue(jsonSchemaValidator.matches(content));
        return content;
    }

    protected Instant getCurrentTime() {
        return Instant.now();
    }

    protected void givenExtractExpired() {
        ensureStatusEmpty();
        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED, getExtractPath(), Instant.now());
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected void givenExtractStarted() {
        ensureStatusEmpty();
        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED, getExtractPath(), Instant.now());
        dataExtractStatus.setBlobName(BLOB_NAME);
        dataExtractStatus.setZippedBlobName(ZIPPED_BLOB_NAME);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(getExtractInterval() + 3, HOURS);
    }


}
