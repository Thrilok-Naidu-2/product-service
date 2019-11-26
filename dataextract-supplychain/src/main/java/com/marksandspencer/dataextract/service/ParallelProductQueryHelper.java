package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.exception.InvalidStatusCodeException;

public class ParallelProductQueryHelper {

    private final String status05 = "05";

    private final String status06 = "06";

    public String getQueryForDeliveryData() {
        String dbQuery = "{ $match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, productId : '$_id', deliveryMethod : '$deliveryData.deliveryMethod',"
                + " delMethDesc : '$deliveryData.delMethDesc', futureDeliveryMethod : '$deliveryData.futureDeliveryMethod', futDelMethDesc : '$deliveryData.futDelMethDesc',"
                + " futDelMethDate : { $ifNull: [ { $dateToString: { format: '%Y-%m-%d', date: '$deliveryData.futDelMethDate'}}, '$$REMOVE' ]} }}";
        return dbQuery;
    }

    public String getQueryForSupplyChainMethod(String status) throws Exception {

        String dbQuery;

        if (status != null && !status.isEmpty()) {

            if (!status.matches("01|02|03|04|05|06|07|08")) {
                throw new InvalidStatusCodeException("The status code entered is invalid");
            }
            dbQuery = "{$match : { $and : [{'outletProduct' : 'Y'}, {'status' : '" + status + "'}]}}#{$project : {'_id' : 0,  productId : '$_id', supplyChainmethod : '$outletProduct', status : '$status'}}";

        } else {
            dbQuery = "{$match : {'outletProduct' : 'Y'}}#{$project : {'_id' : 0,  productId : '$_id', supplyChainmethod : '$outletProduct', status : '$status'}}";
        }
        return dbQuery;
    }
}
