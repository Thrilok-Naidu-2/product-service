package com.marksandspencer.dataextract.service;

public class ParallelProductQueryHelper {

    public String getQueryForDeliveryData() {
        String dbQuery = "{ $match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, productId : '$_id', deliveryMethod : '$deliveryData.deliveryMethod',"
                + " delMethDesc : '$deliveryData.delMethDesc', futureDeliveryMethod : '$deliveryData.futureDeliveryMethod', futDelMethDesc : '$deliveryData.futDelMethDesc',"
                + " futDelMethDate : { $ifNull: [ { $dateToString: { format: '%Y-%m-%d', date: '$deliveryData.futDelMethDate'}}, '$$REMOVE' ]} }}";
        return dbQuery;
    }

    public String getQueryForSupplyChainMethod() {

        String activeProduct = "05";
        String dbQuery = "{$match : { $and : [{'outletProduct' : 'Y'}, {'status' : '" + activeProduct + "'}]}}#{$project : {'_id' : 0,  productId : '$_id', supplyChainmethod : '$outletProduct'}}";
        return dbQuery;
    }
}
