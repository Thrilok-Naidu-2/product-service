package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductDataExtractConstants;
import org.springframework.beans.factory.annotation.Value;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import java.util.Locale;


public class ProductQueryHelper  {

	@Value("${processing.fullProductExtract.queryTimeInDays}")
	private int daysToMinus;

	private final String dateToStringQuery = 	"{ '$cond': { if:  { '$not':['%s']} , then: '$$REMOVE', else: { $dateToString: { format: '%%Y-%%m-%%dT%%H:%%M:%%SZ', date: '%s' } } }}";



    public String getQueryForBomExtract() {
        String dbQuery = matchForBoms()
				+ project();
        return dbQuery;
    }
 private String getDateToStringQuery(String field){
    	return String.format(dateToStringQuery, field, field);
 }
    public String getQueryForFoodExtract() {
        String dbQuery = matchForAssortmentListType(ProductDataExtractConstants.FOODS)
                    + "{'$project':{'_id':0,'productId':'$_id','lastUpdatedSource' :1,'productDescriptions' :1,'parentProductId':1,"
				    + "'legacyProductId':1,'productType':1,'merchandiseCat':1,'productCategory':1,'barcodes':1,'status':1,'assortmentListType':1,"
				    + "'strokeNumber':1,'hierarchyLevel8':1,'barcodeIndicator':1,'colourDesc':1,'colourCode':1,'customs':1,'consumerInformation':1,"
					+ "'size':1,'legacySize':1,'colours':1,'season':1,'baseTradeItemFormat':1,"
					+ "'version':1,'groups':1,'tax':1,'strokeDesc':1,'storeDisplaySales':1,'freshChilled':1,'suppliers':1,'pack':1,"
					+ 	" $map: { "
					+ 	" input: "
					+	"'$demandPlanning',"
					+ 	"as: 'demand',"
					+ 	"in: {"
					+  	"'country':'$$$demand.country',"
					+  	"'salesProfile':'$$$demand.salesProfile','salesProfilesDesc':'$$$demand.salesProfileDesc',	"
					+	"'demandPlanningStatus':'$$$demand.demandPlanningStatus',"
					+ 	"'activationDate' :" + getDateToStringQuery("$$$demand.activationDate")+","
					+ 	"'activeForOrderingStart' :" + getDateToStringQuery("$$$demand.activeForOrderingStart")+","
					+	"'activeForOrderingEnd' :" + getDateToStringQuery("$$$demand.activeForOrderingEnd")+""
					+  	"}}},"
					+ "'properties':1,'hierarchies':1,'pack':1,'productHierarchies':1}}";
        return dbQuery;
    }

    public String getQueryForCandhExtract() {
        String dbQuery = matchForCandh(ProductDataExtractConstants.C_AND_H, ProductDataExtractConstants.OUTLET)
				+ 	"{'$project':{'_id':0,'productId':'$_id','productDescriptions' :1,'parentProductId':1,"
				+	"'lastUpdatedSource' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$lastUpdatedSource' } },"
				+ 	"'legacyProductId':1,'productType':1,'merchandiseCat':1,'productCategory':1,'barcodes':1,'status':1,'assortmentListType':1,"
				+ 	"'strokeNumber':1,'hierarchyLevel8':1,'barcodeIndicator':1,'colourDesc':1,'colourCode':1,'customs':1,"
				+ 	"'size':1,'legacySize':1,'colours':1,'season':1,'baseTradeItemFormat':1,"
				+ 	"'demandPlanning': {"
				+ 	" $map: { "
				+ 	" input: "
				+	"'$demandPlanning',"
				+ 	"as: 'demand',"
				+ 	"in: {"
				+  	"'country':'$$$demand.country',"
				+  	"'salesProfile':'$$$demand.salesProfile','salesProfilesDesc':'$$$demand.salesProfileDesc',	"
				+	"'demandPlanningStatus':'$$$demand.demandPlanningStatus',"
				+	"'activationDate' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: 'activationDate' } },"
				/*+ 	"'activationDate' :" + getDateToStringQuery("$$$demand.activationDate")+","*/
				+ 	"'activeForOrderingStart' :" + getDateToStringQuery("$$$demand.activeForOrderingStart")+","
				+	"'activeForOrderingEnd' :" + getDateToStringQuery("$$$demand.activeForOrderingEnd")+""
				+  	"}}},"
				+ 	"'version':1,'groups':1,'tax':1,'strokeDesc':1,'storeDisplaySales':1,'freshChilled':1,'suppliers':1,'pack':1,"
				+ 	"'properties':1,'hierarchies':1,'pack':1,'productHierarchies':1}}";
        return dbQuery;
    }

    public String getQueryForFullExtract() {
        String dbQuery =  "{'$project':{'_id':0,'productId':'$_id','productDescriptions' :1,'parentProductId':1,"
				+	"'lastUpdatedSource' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$lastUpdatedSource' } },"
				+	"'legacyProductId':1,'productType':1,'merchandiseCat':1,'productCategory':1,'barcodes':1,'status':1,'assortmentListType':1,"
				+	"'strokeNumber':1,'hierarchyLevel8':1,'barcodeIndicator':1,'colourDesc':1,'colourCode':1,'customs':1,'consumerInformation':1,"
				+	"'size':1,'legacySize':1,'colours':1,'season':1,'baseTradeItemFormat':1,"
				+	"'version':1,'groups':1,'tax':1,'strokeDesc':1,'storeDisplaySales':1,'freshChilled':1,'suppliers':1,'pack':1,"
				+	"'properties':1,'hierarchies':1,'pack':1,'productHierarchies':1,"
				+ 	"'demandPlanning': {"
				+ 	" $map: { "
				+ 	" input: "
				+	"'$demandPlanning',"
				+ 	"as: 'demand',"
				+ 	"in: {"
				+  	"'country':'$$$demand.country',"
				+  	"'salesProfile':'$$$demand.salesProfile','salesProfilesDesc':'$$$demand.salesProfileDesc',	"
				+	"'demandPlanningStatus':'$$$demand.demandPlanningStatus',"
				+	"'activationDate' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$$$demand.activationDate' } } ,"
				+ 	"'activeForOrderingStart' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$$$demand.activeForOrderingStart' } } ,"
				+	"'activeForOrderingEnd' :" + getDateToStringQuery("$$$demand.activeForOrderingEnd")+","
				+  	"}}},"
				+  	"'version': {"
				+  	" $map: { "
				+  	" input: "
				+	"'$version',"
				+ 	"as: 'ver',"
				+  	"in: {"
				+  	"'version':'$$$ver.version',"
				+  	"'depth':'$$$ver.depth','height':'$$$ver.height',	"
				+  	"'width':'$$$ver.width',"
				+  	"'unitsOfDimension':'$$$ver.unitsOfDimension',"
				+  	"'repStartDate' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$$$ver.repStartDate' } } ,"
				+  	"'repEndDate' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$$$ver.repEndDate' } } ,"
				+	"'barcodes':'$$$ver.barcodes',"
				+	"'volume':'$$$ver.volume',"
				+	"'unitsOfVolume':'$$$ver.unitsOfVolume',"
				+	"'grossWeight':'$$$ver.grossWeight',"
				+	"'unitNetWeight':'$$$ver.unitNetWeight',"
				+	"'drainedWeight':'$$$ver.drainedWeight',"
				+	"'unitsOfWeight':'$$$ver.unitsOfWeight',"
				+	"'comparativePricing':'$$$ver.comparativePricing',"
				+  	"}}}"
				+  	"}}";
        return dbQuery;
    }

	public String getQueryForProductDeleteExtract() {
		Instant queryTime = ZonedDateTime.now(ZoneOffset.UTC).minusDays(daysToMinus).toInstant();

		DateTimeFormatter formatter =
				DateTimeFormatter.ISO_INSTANT
						.withLocale( Locale.UK )
						.withZone( ZoneId.systemDefault() );

		String date = formatter.format( queryTime );
		String dbQuery = matchForProductDeletion(date)
				+ 	"{'$project':{'_id':0,'productId':'$_id',"
				+ 	"'lastUpdatedSource' : { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$lastUpdatedSource' } },"
				+ 	"'status':1,'assortmentListType':1,"
				+ 	"'version':1"
				+ 	"}}";
		return dbQuery;
	}

    private String matchForAssortmentListType(String assortmentListType) {
        return "{'$match':{'assortmentListType':'" +  assortmentListType + "'}}#";
    }

    private String matchForBoms() {
		return "{'$match':{'boms': { '$ne':null }}}#";
	}

	private String matchForCandh(String candh, String outlet) {


		return "{'$match':{'assortmentListType':{'$in':['" + candh + "', '"  + outlet + "']}}}#";

	}

	private String matchForProductDeletion(String queryTime) {
		return "{'$match':{'lastUpdatedSource':{'$gt': new ISODate('" + queryTime + "')}}}#";
	}

	private String project() {

    	return  "{'$project':{'_id':0,'productId':'$_id','boms': 1}}" ;
	}

}
