package com.marksandspencer.dataextract.service;

public class ParallelProductQueryHelper {

    private final String status05Product = "05";

    private final String status06Product = "06";

    public String getQueryForDeliveryData() {
        String dbQuery = "{ $match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, productId : '$_id', deliveryMethod : '$deliveryData.deliveryMethod',"
                + " delMethDesc : '$deliveryData.delMethDesc', futureDeliveryMethod : '$deliveryData.futureDeliveryMethod', futDelMethDesc : '$deliveryData.futDelMethDesc',"
                + " futDelMethDate : { $ifNull: [ { $dateToString: { format: '%Y-%m-%d', date: '$deliveryData.futDelMethDate'}}, '$$REMOVE' ]} }}";
        return dbQuery;
    }

    public String getQueryForSupplyChainMethod() {

        String dbQuery = "{$match : { $and : [{'outletProduct' : 'Y'}, {'status':{ $in :['" + status05Product + "' ,'" + status06Product + "']}}]}}#{$project : {'_id' : 0,  productId : '$_id', supplyChainmethod : '$outletProduct', status : '$status'}}";
        return dbQuery;
    }
}
