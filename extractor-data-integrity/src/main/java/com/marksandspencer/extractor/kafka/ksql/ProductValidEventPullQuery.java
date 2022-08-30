package com.marksandspencer.extractor.kafka.ksql;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private String productFullDocumentEventStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public  final String Pull_Query_sql_1 = "SELECT PRODUCTID, STATUS FROM ";

    public  final String Pull_Query_sql_2 = " WHERE ROWTIME > ";

    public  final String Pull_Query_sql_3 = " AND ROWTIME < ";

    public  final String Pull_Query_sql_valid = " AND STATUS IN ('03' , '04' , '05', '06' , '07') " ;

    public  final String Pull_Query_sql_DEL = "STATUS = '08' " ;

    public  final String Pull_Query_sql_4 = ";";

    public  final String Product_id = "PRODUCTID";

    @Autowired
    public Client client;

    public List<String> getValidProductsEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(Pull_Query_sql_1).append(productFullDocumentEventStream).append(Pull_Query_sql_2).append(startTime)
                .append(Pull_Query_sql_3).append(endTime).append(" WHERE ").append(Pull_Query_sql_valid).append(Pull_Query_sql_4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = client.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(Product_id)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Event recon failed", e);
        }
        logger.info("streamDataMap size:" + streamDataMap.size());
        return streamDataMap;
    }

    public List<String> getDeletedProductsEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(Pull_Query_sql_1).append(productFullDocumentEventStream).append(Pull_Query_sql_2).append(startTime)
                .append(Pull_Query_sql_3).append(endTime).append(Pull_Query_sql_DEL).append(Pull_Query_sql_4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = client.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(Product_id)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Event recon failed", e);
        }
        logger.info("streamDataMap size:" + streamDataMap.size());
        return streamDataMap;
    }
}
