package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

public class ProductValidEventPullQuery {

    @Value("${ksqlDB.productFullDocumentEventStream}")
    private static String productFullDocumentEventStream;

    public static final String PULL_QUERY_SQL_1 = "SELECT DATA->PRODUCTID, DATA->STATUS FROM ";

    public static final String PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String PULL_QUERY_SQL_VALID = "DATA->STATUS IN ('03' , '04' , '05', '06' , '07')" ;

    public static final String PULL_QUERY_SQL_DEL = "DATA->STATUS = '08'" ;

    public static final String PULL_QUERY_SQL_4 = ";";

    public static final String PRODUCT_ID = "PRODUCTID";

    @Autowired
    public static Client ksqlDbClient;

    public static List<String> getValidProductsEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(productFullDocumentEventStream).append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3).append(endTime).append(PULL_QUERY_SQL_VALID).append(PULL_QUERY_SQL_4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(PRODUCT_ID)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            //logger.error("Event recon failed", e);
        }
        //logger.info("streamDataMap size:" + streamDataMap.size());
        return streamDataMap;
    }

    public static List<String> getDeletedProductsEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(productFullDocumentEventStream).append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3).append(endTime).append(PULL_QUERY_SQL_DEL).append(PULL_QUERY_SQL_4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(PRODUCT_ID)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            //logger.error("Event recon failed", e);
        }
        //logger.info("streamDataMap size:" + streamDataMap.size());
        return streamDataMap;
    }
}
