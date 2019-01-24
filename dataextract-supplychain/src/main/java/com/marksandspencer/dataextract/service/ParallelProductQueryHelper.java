package com.marksandspencer.dataextract.service;

public class ParallelProductQueryHelper {

    public String getQueryForDeliveryData() {
		String dbQuery = "{$match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, 'productId' : '$_id', deliveryData : 1 }}";
        return dbQuery;
    }

    public String getQueryForSupplyChainMethod() {
        String dbQuery = "{$match : {'outletProduct' : 'Y'}}#{$project : {'_id' : 0,  product_id : '$_id', supplychain : '$outletProduct'}}";
        return dbQuery;
    }
}
