package com.marksandspencer.dataextract.testutils;

/**
 * this class is used to store all the common aggregation stages being used in prie aggregation query.
 */
public class QueryFactory {

	public static String getQueryForDeliveryData() {
		String dbQuery = "{ $match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, productId : '$_id', deliveryMethod : '$deliveryData.deliveryMethod',"
				+ " delMethDesc : '$deliveryData.delMethDesc', futureDeliveryMethod : '$deliveryData.futureDeliveryMethod', futDelMethDesc : '$deliveryData.futDelMethDesc',"
				+ " futDelMethDate : { $ifNull: [ { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$deliveryData.futDelMethDate'}}, '$$REMOVE' ]} }}";
		return dbQuery;
	}

	public static String getQueryForSupplyChainMethod() {
		String dbQuery = "{$match : {'outletProduct' : 'Y'}}#{$project : {'_id' : 0,  productId : '$_id', supplyChainmethod : '$outletProduct'}}";
		return dbQuery;
	}


}
