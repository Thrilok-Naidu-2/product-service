package com.marksandspencer.dataextract.testutils;

/**
 * this class is used to store all the common aggregation stages being used in prie aggregation query.
 */
public class QueryFactory {

	public static String getQueryForDeliveryData() {
		String dbQuery = "{$match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, 'productId' : '$_id', deliveryData : 1 }}";
		return dbQuery;
	}

	public static String getQueryForSupplyChainMethod() {
		String dbQuery = "{$match : {'outletProduct' : 'Y'}}#{$project : {'_id' : 0,  product_id : '$_id', supplychain : '$outletProduct'}}";
		return dbQuery;
	}


}
