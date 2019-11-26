package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.exception.InvalidStatusCodeException;

/**
 * this class is used to store all the common aggregation stages being used in prie aggregation query.
 */
public class QueryFactory {

	private static final String status05Product = "05";

	private static final String status06Product = "06";

	public static String getQueryForDeliveryData() {
		String dbQuery = "{ $match : {'deliveryData' : { $ne : null }}}#{'$project': {'_id' : 0, productId : '$_id', deliveryMethod : '$deliveryData.deliveryMethod',"
				+ " delMethDesc : '$deliveryData.delMethDesc', futureDeliveryMethod : '$deliveryData.futureDeliveryMethod', futDelMethDesc : '$deliveryData.futDelMethDesc',"
				+ " futDelMethDate : { $ifNull: [ { $dateToString: { format: '%Y-%m-%d', date: '$deliveryData.futDelMethDate'}}, '$$REMOVE' ]} }}";
		return dbQuery;
	}

	public static String getQueryForSupplyChainMethod(String status) {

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
