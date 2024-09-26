package com.marksandspencer.dataextract.service;


import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;


public class ParallelProductQueryHelper {



    public String getQueryForDeliveryData() {
        String dbQuery = "{ $match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, productId : '$_id', deliveryMethod : '$deliveryData.deliveryMethod',"
                + " delMethDesc : '$deliveryData.delMethDesc', futureDeliveryMethod : '$deliveryData.futureDeliveryMethod', futDelMethDesc : '$deliveryData.futDelMethDesc',"
                + " futDelMethDate : { $ifNull: [ { $dateToString: { format: '%Y-%m-%d', date: '$deliveryData.futDelMethDate'}}, '$$REMOVE' ]} }}";
        return dbQuery;
    }

    public String getQueryForSupplyChainMethod(String status)  {

        if (!isStatusCodePresent(status)) {
            return "{$match : {'outletProduct' : 'Y'}}#{$project : {'_id' : 0,  productId : '$_id', supplyChainmethod : '$outletProduct', status : '$status'}}";
        } else {
            return "{$match : { $and : [{'outletProduct' : 'Y'}, {'status' : {$in:[" + getFormattedStatusCode(status) + "]}}]}}#{$project : {'_id' : 0,  productId : '$_id', supplyChainmethod : '$outletProduct', status : '$status'}}";
        }
    }

    private String getFormattedStatusCode(String status) {
        return Arrays.stream(status.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining("','", "'", "'"));
    }

    private boolean isStatusCodePresent(String status) {
        if (StringUtils.isBlank(status)) {
            return false;
        }
        return  Arrays.stream(status.split(","))
                .map(String::trim)
                .anyMatch(s -> !s.isEmpty());
    }
}
