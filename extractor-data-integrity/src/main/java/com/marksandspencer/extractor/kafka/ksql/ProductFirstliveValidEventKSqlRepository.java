package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Component
public class ProductFirstliveValidEventKSqlRepository {

    @Value("${ksqlDB.productFirstliveFullDocumentEventStream}")
    private String productFirstliveFullDocumentEventStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public  final String pullQuerySql1 = "SELECT PRODUCTID FROM ";

    public  final String pullQuerySql2 = " WHERE ROWTIME > ";

    public  final String pullQuerySql3 = " AND ROWTIME < ";

    public  final String pullQuerySqlActive = " AND STATUS = '05' " ;

    public  final String pullQuerySqlDelete = " AND STATUS = '08' " ;

    public  final String pullQuerySql4 = ";";

    public  final String productId = "PRODUCTID";


    @Autowired
    Client ksqlDbClient;

    public List<String> getFirstliveFullDocEventsActiveProducts(long startTime, long endTime) {
        String pullQuerySqlForActive = new StringBuilder(pullQuerySql1).append(productFirstliveFullDocumentEventStream).append(pullQuerySql2).append(startTime)
                .append(pullQuerySql3).append(endTime).append(pullQuerySqlActive).append(pullQuerySql4).toString();
        List<String> streamDataMap1 = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySqlForActive, properties).get();
            streamDataMap1 = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(productId)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Firstlive active event recon failed", e);
        }
        logger.info("streamDataMap size for firstlive events - Active products : " + streamDataMap1.size());
        return streamDataMap1;
    }

    public List<String> getFirstliveFullDocEventsDeletedProducts(long startTime, long endTime) {
        String pullQuerySqlForDelete = new StringBuilder(pullQuerySql1).append(productFirstliveFullDocumentEventStream).append(pullQuerySql2).append(startTime)
                .append(pullQuerySql3).append(endTime).append(pullQuerySqlDelete).append(pullQuerySql4).toString();
        List<String> streamDataMap1 = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySqlForDelete, properties).get();
            streamDataMap1 = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(productId)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Firstlive delete event recon failed", e);
        }
        logger.info("streamDataMap size for firstlive events - Delete products : " + streamDataMap1.size());
        return streamDataMap1;
    }
}