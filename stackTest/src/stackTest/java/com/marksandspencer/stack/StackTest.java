package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import com.marksandspencer.stack.repository.ProductRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ExtractableResponse;
import junit.framework.TestCase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit4.SpringRunner;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.jms.JMSException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.StringWriter;
import java.net.URL;
import java.util.Iterator;

import static com.marksandspencer.stack.helper.JsonUtil.getJsonField;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonTreeFromUri;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class StackTest {

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private ProductRepository productRepository;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private JmsTemplate jmsTemplate;

    private String baseApiPath;

    private URL sampleResourceUri;

    private URL expectedJsonUri;

    private String sampleProdId;

    private String dynamicAttributeValue;

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + "/api/products/v1/";
        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        sampleResourceUri = StackTest.class.getClassLoader().getResource("sample-product.xml");
        expectedJsonUri = StackTest.class.getClassLoader().getResource("expected_result.json");
        dynamicAttributeValue = "0000099999999";
    }

    @After
    public void tearDown() {
        productRepository.delete(sampleProdId);
    }


    @Test
    public void testPushMessageGetProduct() throws JMSException {
        final String editedMessage = getModifiedXmlFile();
        final JsonNode expectedJson = getJsonTreeFromUri(expectedJsonUri);
        //push MQ message
        simpleSend(editedMessage);
        // ensure message has fed through by waiting
        timeWait();
        // call API
        final ExtractableResponse response = given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(baseApiPath + "id/" + sampleProdId)
                .then()
                .extract();
        assertThat("Status code is not as expected. Returned " + response.statusCode() , response.statusCode() , equalTo(HttpStatus.OK.value()));
        final JsonPath path = response.body().jsonPath();
        assertThat("ProductId is not as expected",
                path.get("productId"), equalTo(sampleProdId));
        assertThat("ParentProductId is not as expected",
                path.get("parentProductId"), equalTo(dynamicAttributeValue));
        assertThat("productCategory is not as expected",
                path.get("productCategory"), equalTo(getJsonField(expectedJson, "productCategory")));
        assertThat("merchandiseCat is not as expected",
                path.get("merchandiseCat"), equalTo(getJsonField(expectedJson, "merchandiseCat")));
        assertThat("status is not as expected",
                path.get("status"), equalTo(getJsonField(expectedJson, "status")));

        assertThat("productType is not as expected",
                path.get("productType"), equalTo(getJsonField(expectedJson, "productType")));
        assertThat("createdTimestamp is not as expected",
                path.get("createdTimestamp"), equalTo(getJsonField(expectedJson, "createdTimestamp")));
        assertThat("createdOn is not as expected",
                path.get("createdOn"), equalTo(getJsonField(expectedJson, "createdOn")));
        assertThat("lastChange is not as expected",
                path.get("lastChange"), equalTo(getJsonField(expectedJson, "lastChange")));
        assertThat("strokeNumber is not as expected",
                path.get("strokeNumber"), equalTo(getJsonField(expectedJson, "strokeNumber")));

        assertThat("colourCode is not as expected",
                path.get("colourCode"), equalTo(getJsonField(expectedJson, "colourCode")));
        assertThat("hierarchyLevel8 is not as expected",
                path.get("hierarchyLevel8"), equalTo(getJsonField(expectedJson, "hierarchyLevel8")));
        assertThat("alcoholPercentage is not as expected",
                path.get("alcoholPercentage"), equalTo(getJsonField(expectedJson, "alcoholPercentage")));
        assertThat("Barcode UPC is not as expected",
                path.get("barcodes.UPC"), equalTo(expectedJson.get("barcodes").get("UPC").asText()));
        assertThat("Barcode EAN13 is not as expected",
                path.get("barcodes.EAN13"), equalTo(expectedJson.get("barcodes").get("EAN13").asText()));
        assertThat("Barcode EAN8 is not as expected",
                path.get("barcodes.EAN8"), equalTo(expectedJson.get("barcodes").get("EAN8").asText()));
        assertThat("Barcode SHORTCODE is not as expected",
                path.get("barcodes.SHORTCODE"), equalTo(expectedJson.get("barcodes").get("SHORTCODE").asText()));
        assertThat("productDescriptions should be of size 2",
                path.get("productDescriptions"), hasSize(2));

        assertDescriptions(path, expectedJson);
    }


    private void assertDescriptions(final JsonPath restResponseJsonPath, final JsonNode expectedJson) {
        final String longDesc = restResponseJsonPath.get("productDescriptions.findAll {it.textDescType == 'LONG_DESCRIPTION'}.textDesc[0]");
        final String tillDesc = restResponseJsonPath.get("productDescriptions.findAll {it.textDescType == 'TILL_DESCRIPTION'}.textDesc[0]");
        for (Iterator<JsonNode> it = expectedJson.get("productDescriptions").elements(); it.hasNext(); ) {
            final JsonNode node = it.next();
            if ((node.get("textDescType").asText()).equals("LONG_DESCRIPTION")) {
                assertThat(node.get("textDesc").asText(), equalTo(longDesc));
            }
            if ((node.get("textDescType").asText()).equals("TILL_DESCRIPTION")) {
                assertThat(node.get("textDesc").asText(), equalTo(tillDesc));
            }
        }
    }


    private void simpleSend(final String editedMessage) {
        jmsTemplate.send(session -> session.createTextMessage(editedMessage));
    }

    private String getModifiedXmlFile() {
        try {
            final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            final DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
            final Document document = documentBuilder.parse(sampleResourceUri.getPath());
            sampleProdId = document.getElementsByTagName("ArticleNo").item(0).getTextContent();
            final NodeList list = document.getElementsByTagName("ParentArticleNo");
            for (int i = 0; i < list.getLength(); i++) {
                list.item(i).setTextContent(dynamicAttributeValue);
            }
            final StringWriter writer = new StringWriter();
            TransformerFactory.newInstance().newTransformer().transform(new DOMSource(document), new StreamResult(writer));
            return writer.getBuffer().toString();
        } catch (SAXException | IOException | ParserConfigurationException | TransformerException e) {
            e.printStackTrace();
            TestCase.fail();
        }
        return "";
    }

    private void timeWait() {
        try {
            System.out.println("Sleeping");
            Thread.sleep(15000);
            System.out.println("Awake");
        } catch (InterruptedException e) {
            e.printStackTrace();
            TestCase.fail();
        }
    }


}
