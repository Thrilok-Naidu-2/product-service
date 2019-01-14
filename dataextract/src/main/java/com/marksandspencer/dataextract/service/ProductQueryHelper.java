package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductDataExtractConstants;


public class ProductQueryHelper  {


    public String getQueryForBomExtract() {
        String dbQuery = matchForBoms()
				+ "{'$project':{'_id':0,'productId':'$_id','boms': 1}}";
        return dbQuery;
    }

    public String getQueryForFoodExtract() {
        String dbQuery = matchForAssortmentListType(ProductDataExtractConstants.FOODS)
                    + "{'$project':{'_id':0,'productId':'$_id','lastUpdatedSource' :1,'productDescriptions' :1,'parentProductId':1,"
				    + "'legacyProductId':1,'productType':1,'merchandiseCat':1,'productCategory':1,'barcodes':1,'status':1,'assortmentListType':1,"
				    + "'strokeNumber',:1,'hierarchyLevel8':1,'barcodeIndicator':1,'colourDesc':1,'colourCode':1,'customs':1,'consumerInformation':1,"
					+ "'size':1,'legacySize':1,'colours':1,'season':1,'isEcomExclusive':0,'ecomExclusive':'$isEcomExclusive','baseTradeItemFormat':1,"
					+ "'demandPlanning':1,'version':1,'groups':1,'tax':1,'strokeDesc':1,'storeDisplaySales':1,'freshChilled':1,'suppliers':1,'pack':1,"
					+ "'properties':1,'hierarchies':1,'pack':1,'productHierarchies':1}}";
        return dbQuery;
    }

    public String getQueryForCandhExtract() {
        String dbQuery = matchForCandh(ProductDataExtractConstants.C_AND_H, ProductDataExtractConstants.OUTLET)
				+ "{'$project':{'_id':0,'productId':'$_id','boms': {'$concatArrays': ['bomProductId':1,'quantity':1,'unitQuantity':1]}}}";
        return dbQuery;
    }

    public String getQueryForFullExtract() {
        String dbQuery = "{'$project':{'_id':0,'productId':'$_id','boms': {'$concatArrays': ['bomProductId':1,'quantity':1,'unitQuantity':1]}}}";
        return dbQuery;
    }

    private String matchForAssortmentListType(String assortmentListType) {
        return "{'$match':{'assortmentListType':'" +  assortmentListType + "'}}#";
    }

    private String matchForBoms() {
		return "{'$match':{'boms': { '$ne':null }}}#";
	}

	private String matchForCandh(String candh, String outlet) {

		//return "{ '$match': { '$in': [ { 'assortmentListType': '" +  C_AND_H + "'  }, { 'assortmentListType': '" + Outlet +"' } ] } }#";
		//return "{'$match':{'assortmentListType': [ { score: { $gt: 70, $lt: 90 } }, { views: { $gte: 1000 } } ]}}#";
		return "{ '$in': [  'assortmentListType': ['" +  candh + "', '"  + outlet + "'] ] }";

	}

}
