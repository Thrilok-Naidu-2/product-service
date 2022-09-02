package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Component
public class ProductValidEventPullQuery {

    @Value("${ksqlDB.productFullDocumentEventStream}")
    private String productFullDocumentEventStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public  final String pullQuerySql1 = "SELECT PRODUCTID FROM ";

    public  final String pullQuerySql2 = " WHERE ROWTIME > ";

    public  final String pullQuerySql3 = " AND ROWTIME < ";

    public  final String pullQuerySqlValid = " AND STATUS IN ('03' , '04' , '05', '06' , '07') " ;

    public  final String pullQuerySqlDel = " AND STATUS = '08' " ;

    public  final String pullQuerySql4 = ";";

    public  final String productId = "PRODUCTID";

    @Autowired
    public Client client;

    public List<String> getValidProductsEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(pullQuerySql1).append(productFullDocumentEventStream).append(pullQuerySql2).append(startTime)
                .append(pullQuerySql3).append(endTime).append(pullQuerySqlValid).append(pullQuerySql4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = client.executeQuery(pullQuerySql, properties).get();
            logger.info("Raw stream data: " + streamData.toString());
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(productId)).collect(Collectors.toList());
            logger.info("Raw stream data map: " + streamData.toString());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Event recon failed", e);
        }
        logger.info("Deleted streamDataMap size:" + streamDataMap.size());
        return streamDataMap;
    }

    public List<String> getDeletedProductsEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(pullQuerySql1).append(productFullDocumentEventStream).append(pullQuerySql2).append(startTime)
                .append(pullQuerySql3).append(endTime).append(pullQuerySqlDel).append(pullQuerySql4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = client.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(productId)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Event recon failed", e);
        }
        logger.info("Deleted streamDataMap size:" + streamDataMap.size());
        return streamDataMap;
    }
}
