package factory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.eventgenerator.domain.event.FirstliveEvent;
import com.marksandspencer.eventgenerator.domain.kafka.Product;
import com.marksandspencer.eventgenerator.domain.kafka.RawEvent;
import com.marksandspencer.utils.files.FileUtils;

import java.time.Instant;

public class ProductFirstliveFactory {
    private static final String DATA = "8263C0DFEA000000012B022C0100296E5A10047AF84B82B15940858F8B4759CF2BF192463C5F6964003C62393335653134362D383733392D343362632D396165342D656363623734666631656463000004";

    private static final String OPERATION_TYPE = "replace";

    private static final String DEFAULT_ID = "b935e146-8739-43bc-9ae4-eccb74ff1edc";

    private static final String DEFAULT_PRODUCT_ID = "111111111100011124";

    private static final Instant DEFAULT_STATUS_ACTIVE_DATE = Instant.parse("2017-03-14T13:23:03Z");

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/products/v1";

    private static final String SUBJECT = "/api/products/v1/firstlive/id/111111111100011124";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.productfirstlive.all";

    private static final String PRODUCT_FIRSTLIVE_SAMPLE_JSON = "sample-product-firstlive.json";


    public static RawEvent buildRawEvent()  {

        RawEvent rawEvent = new RawEvent();

        RawEvent.ClusterTime clusterTime = new RawEvent.ClusterTime();
        RawEvent.ClusterTimeStamp clusterTimeStamp = new RawEvent.ClusterTimeStamp();
        clusterTimeStamp.setT(1612447509L);
        clusterTime.setClusterTimeStamp(clusterTimeStamp);
        rawEvent.setClusterTime(clusterTime);
        RawEvent.DocumentKey documentKey = new RawEvent.DocumentKey();
        documentKey.setId(DEFAULT_ID);
        rawEvent.setDocumentKey(documentKey);
        Product fullDocument = buildFullDocument();
        rawEvent.setFullDocument(fullDocument);

        RawEvent.IdData idData = new RawEvent.IdData();
        idData.setData(DATA);
        rawEvent.setId(idData);
        rawEvent.setOperationType(OPERATION_TYPE);
        return rawEvent;
    }

    private static Product buildFullDocument()  {

        String json = FileUtils.readFile(PRODUCT_FIRSTLIVE_SAMPLE_JSON);
        ObjectMapper mapper = new ObjectMapper();
        Product product = new Product();
        try {
            product = mapper.readValue(json, Product.class);
            product.setStatusActiveDate(DEFAULT_STATUS_ACTIVE_DATE);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return product;
    }

    private static com.marksandspencer.eventgenerator.domain.event.Product buildData()  {
        String json = FileUtils.readFile(PRODUCT_FIRSTLIVE_SAMPLE_JSON);
        ObjectMapper mapper = new ObjectMapper();
        com.marksandspencer.eventgenerator.domain.event.Product product = new com.marksandspencer.eventgenerator.domain.event.Product();
        try {
            mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
            product = mapper.readValue(json, com.marksandspencer.eventgenerator.domain.event.Product.class);
            product.setStatusActiveDate(DEFAULT_STATUS_ACTIVE_DATE);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return product;
    }

    public static FirstliveEvent buildEvent()  {
        FirstliveEvent firstliveEvent = new FirstliveEvent();
        firstliveEvent.setId(DATA);
        firstliveEvent.setDatacontenttype(CONTENT_TYPE);
        firstliveEvent.setSource(SOURCE);
        firstliveEvent.setSpecversion(SPEC_VERSION);
        firstliveEvent.setSubject(SUBJECT);
        final Instant instant = Instant.parse("2021-02-05T17:40:36Z");
        firstliveEvent.setTime(instant);
        firstliveEvent.setType(TYPE);
        firstliveEvent.setData(buildData());
        return firstliveEvent;
    }



}
