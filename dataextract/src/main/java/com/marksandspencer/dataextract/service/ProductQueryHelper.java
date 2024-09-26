package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductDataExtractConstants;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.FOODS;


public class ProductQueryHelper  {

    @Value("${processing.productextract.queryTimeInDays}")
    private int daysToMinus;

    private final String dateToStringQuery =     "{ '$cond': { if:  { '$not':['%1$s']} , then: '$$REMOVE', else: { $dateToString: { format: '%2$s', date: '%1$s' } } }}";

    private static final String COMMA_STRING = ",";

    private static final String DATE_TIME = "%Y-%m-%dT%H:%M:%SZ";

    private static final String DATE = "%Y-%m-%d";


    public String getQueryForBomExtract() {
        String dbQuery = matchForBoms()
                + project();
        return dbQuery;
    }


    public String getQueryForFoodExtractDelta(final String updatedSince) {

        return matchAssortmentListTypeAndUpdatedSince(FOODS, updatedSince)
                + getFoodsProjection();
    }

    public String getQueryForFoodExtract() {

        return matchForAssortmentListType(FOODS)
                + getFoodsProjection();
    }

    private String getFoodsProjection() {
        return
                "{'$project':{'_id':0,'productId':'$_id','productDescriptions' :1,'parentProductId':1,"
                        + " 'lastUpdatedSource' : " + getDateTimeQuery("$lastUpdatedSource") + ","
                        + "'legacyProductId':1,'productType':1,'merchandiseCat':1,'productCategory':1,'barcodes':1,'status':1,"
                        + "'brandId' :{ '$cond': { if:  { '$not':['$brandId']} , then: '$$REMOVE', else: '$brandId'}}, "
                        + "'brandDesc' :{ '$cond': { if:  { '$not':['$brandDesc']} , then: '$$REMOVE', else: '$brandDesc'}}, "
                        + "'assortmentListType':1,"
                        + "'strokeNumber':1,'hierarchyLevel8':1,'barcodeIndicator':1,'colourDesc':1,'colourCode':1," + mapCustoms() + COMMA_STRING
                        + "'consumerInformation':1,'size':1,'legacySize':1,'colours':1,'season':1,'baseTradeItemFormat':1,'productLife':1,'productRestrictions':1,"
                        + "'suspendedDate' :" + getDateQuery("$suspendedDate") + COMMA_STRING
                        + "'groups':1,'tax':1,'strokeDesc':1,'storeDisplaySales':1,'freshChilled':1,'suppliers':1,'ecomExclusive':'$isEcomExclusive',"
                        + commonQueryValues()
                        + "'properties':1,'hierarchies':1,'pack':1,'boms':1,'productHierarchies':1}}";
    }

    public String getQueryForCandhExtract() {
        String dbQuery = matchForCandh(ProductDataExtractConstants.C_AND_H, ProductDataExtractConstants.OUTLET)
                +     "{'$project':{'_id':0,'productId':'$_id','productDescriptions' :1,'parentProductId':1,"
                +    " 'lastUpdatedSource' :{ '$cond': { if:  { '$not':['$lastUpdatedSource']} , then: '$$REMOVE', else: { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$lastUpdatedSource' } } }},"
                +   "'legacyProductId':1,'productType':1,'merchandiseCat':1,'productCategory':1,'barcodes':1,'status':1,"
                +   "'brandId' :{ '$cond': { if:  { '$not':['$brandId']} , then: '$$REMOVE', else: '$brandId'}}, "
                +   "'brandDesc' :{ '$cond': { if:  { '$not':['$brandDesc']} , then: '$$REMOVE', else: '$brandDesc'}}, "
                +   "'assortmentListType':1,"
                +     "'strokeNumber':1,'hierarchyLevel8':1,'barcodeIndicator':1,'colourDesc':1,'colourCode':1," + mapCustoms() + COMMA_STRING
                +     "'size':1,'legacySize':1,'colours':1,'season':1,'baseTradeItemFormat':1,"
                +   "'consumerInformation':1, 'productLife':1, 'productRestrictions':1,'ecomExclusive':'$isEcomExclusive',"
                +     commonQueryValues()
                +     "'groups':1,'tax':1,'strokeDesc':1,'storeDisplaySales':1,'freshChilled':1,'suppliers':1,"
                +     "'suspendedDate' :" + getDateQuery("$suspendedDate") + COMMA_STRING
                +     "'properties':1,'hierarchies':1,'pack':1,'boms':1,'productHierarchies':1}}";
        return dbQuery;
    }

    public String getQueryForFullExtract() {
        String dbQuery =  "{'$project':{'_id':0,'productId':'$_id','productDescriptions' :1,'parentProductId':1,"
                +   "'legacyProductId':1,'productType':1,'merchandiseCat':1,'productCategory':1,'barcodes':1,'status':1,"
                +   "'brandId' :{ '$cond': { if:  { '$not':['$brandId']} , then: '$$REMOVE', else: '$brandId'}}, "
                +   "'brandDesc' :{ '$cond': { if:  { '$not':['$brandDesc']} , then: '$$REMOVE', else: '$brandDesc'}}, "
                +   "'assortmentListType':1,"
                +    "'strokeNumber':1,'hierarchyLevel8':1,'barcodeIndicator':1,'colourDesc':1,'colourCode':1," + mapCustoms() + COMMA_STRING
                +    " 'consumerInformation':1,'lastUpdatedSource' :{ '$cond': { if:  { '$not':['$lastUpdatedSource']} , then: '$$REMOVE', else: { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$lastUpdatedSource' } } }},"
                +    "'size':1,'legacySize':1,'colours':1,'season':1,'baseTradeItemFormat':1,'productLife':1,'productRestrictions':1,"
                +    "'groups':1,'tax':1,'strokeDesc':1,'storeDisplaySales':1,'freshChilled':1,'suppliers':1,"
                +     "'suspendedDate' :" + getDateQuery("$suspendedDate") + COMMA_STRING
                +     commonQueryValues()
                +    "'properties':1,'hierarchies':1,'pack':1,'productHierarchies':1,'boms':1,'ecomExclusive':'$isEcomExclusive'"
                +      "}}";
        return dbQuery;
    }

    public String getQueryForProductDeleteExtract() {
        Instant queryTime = ZonedDateTime.now(ZoneOffset.UTC).minusDays(daysToMinus).toInstant();

        DateTimeFormatter formatter =
                DateTimeFormatter.ISO_INSTANT
                        .withLocale(Locale.UK)
                        .withZone(ZoneId.systemDefault());

        String date = formatter.format(queryTime);
        String dbQuery = matchForProductDeletion(date)
                +     "{'$project':{'_id':0,'productId':'$_id',"
                +    " 'lastUpdatedSource' :{ '$cond': { if:  { '$not':['$lastUpdatedSource']} , then: '$$REMOVE', else: { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$lastUpdatedSource' } } }},"
                +     "'status':1,'assortmentListType':1,"
                +     "'version':1"
                +     "}}";
        return dbQuery;
    }

    private String matchForAssortmentListType(String assortmentListType) {
        return "{'$match':{'assortmentListType':'" +  assortmentListType + "'}}#";
    }

    private String matchAssortmentListTypeAndUpdatedSince(String assortmentListType, String updatedSince) {

        return "{'$match':{'$and':[{'assortmentListType':'" + assortmentListType
                + "'},{'lastUpdated':{'$gte':new ISODate('" + updatedSince + "')}}]}}#";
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

        return  "{'$project':{'_id':0,'productId':'$_id','boms': 1}}";
    }

    private String commonQueryValues() {

        return     "'demandPlanning':{ '$cond': { if:  { '$not':['$demandPlanning']} , then: '$$REMOVE', else: { "
                +     " $map: { "
                +     " input: "
                +    "'$demandPlanning',"
                +     "as: 'demand',"
                +     "in: {"
                +      "'country':'$$$demand.country',"
                +      "'salesProfile':'$$$demand.salesProfile','salesProfileDesc':'$$$demand.salesProfileDesc',    "
                +    "'status':'$$$demand.demandPlanningStatus',"
                +     "'activationDate' :" + getDateQuery("$$$demand.activationDate") + COMMA_STRING
                +     "'activeForOrderingStart' :" + getDateQuery("$$$demand.activeForOrderingStart") + COMMA_STRING
                +    "'activeForOrderingEnd' :" + getDateQuery("$$$demand.activeForOrderingEnd") + ""
                +      "}}}}},"
                +     "'version':{ '$cond': { if:  { '$not':['$version']} , then: '$$REMOVE', else: { "
                +     " $map: { "
                +     " input: "
                +    "'$version',"
                +     "as: 'ver',"
                +     "in: {"
                +      "'version':'$$$ver.version',"
                +      "'depth':'$$$ver.depth','height':'$$$ver.height',"
                +    "'width':'$$$ver.width',"
                +     "'unitsOfDimension':'$$$ver.unitsOfDimension',"
                +     "'volume':'$$$ver.volume',"
                +     "'grossWeight':'$$$ver.grossWeight',"
                +     "'unitsOfWeight':'$$$ver.unitsOfWeight',"
                +     "'unitsOfVolume':'$$$ver.unitsOfVolume',"
                +     "'barcodes':'$$$ver.barcodes',"
                +     "'comparativePricing':'$$$ver.comparativePricing',"
                +    "'unitNetWeight':{ '$cond': { if:  { '$not':['$$$ver.unitNetWeight']} , then: '$$REMOVE', else: '$$$ver.unitNetWeight'}}, "
                +    "'drainedWeight':{ '$cond': { if:  { '$not':['$$$ver.drainedWeight']} , then: '$$REMOVE', else: '$$$ver.drainedWeight'}}, "
                +      "'repStartDate' :" + getDateQuery("$$$ver.repStartDate") + COMMA_STRING
                +      "'repEndDate' :" + getDateQuery("$$$ver.repEndDate") + ""
                +      "}}}}},";
    }

    private String mapCustoms() {
        return  "'customs': {"
                + "'commodityCode':'$customs.commodityCode',"
                + "'tariffs': { '$cond': { if:  { '$not':['$customs.tariffs']} , then: '$$REMOVE', else: { "
                + "'$map': {"
                + "'input': '$customs.tariffs'"
                + "'as' :'tariffs',"
                + "'in': {"
                + "'function':{ '$cond': { if:  { '$not':['$$$tariffs.function']} , then: '$$REMOVE', else: '$$$tariffs.function'}}, "
                + "'countryCode':{ '$cond': { if:  { '$not':['$$$tariffs.countryCode']} , then: '$$REMOVE', else: '$$$tariffs.countryCode'}}, "
                + "'recordTypeDescription':{ '$cond': { if:  { '$not':['$$$tariffs.recordTypeDescription']} , then: '$$REMOVE', else: '$$$tariffs.recordTypeDescription'}}, "
                + "'tariff': { '$cond': { if:  { '$not':['$$$tariffs.tariff']} , then: '$$REMOVE', else: { "
                + "'$map': {"
                + "'input': '$$$tariffs.tariff',"
                + "'in': {"
                + "'startDate':{ '$cond': { if:  { '$not':['$$$this.startDate']} , then: '$$REMOVE', else: " + getDateQuery("$$$this.startDate") + "}},"
                + "'endDate':{ '$cond': { if:  { '$not':['$$$this.endDate']} , then: '$$REMOVE', else: " + getDateQuery("$$$this.endDate") + "}},"
                + "'tariffCode':{ '$cond': { if:  { '$not':['$$$this.tariffCode']} , then: '$$REMOVE', else: '$$$this.tariffCode'}}, "
                + "}}}}}}}}}}}";
    }

    private String getDateQuery(String field) {

        return String.format(dateToStringQuery, field, DATE);
    }

    private String getDateTimeQuery(String field) {

        return String.format(dateToStringQuery, field, DATE_TIME);
    }

}
