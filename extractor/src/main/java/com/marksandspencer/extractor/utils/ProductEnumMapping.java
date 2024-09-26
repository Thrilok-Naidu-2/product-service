package com.marksandspencer.extractor.utils;

import com.marksandspencer.extractor.domain.persistence.DeliveryMethodEnums;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;
import com.marksandspencer.extractor.enums.BomUnitQuantityEnum;
import com.marksandspencer.extractor.enums.HazardousMaterialDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeEnum;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import static com.marksandspencer.utils.enumconverters.EnumMapping.putEnumValues;

@Component
public class ProductEnumMapping implements EnumMapping, InitializingBean {


    public void initializeEnumValues() {

        putEnumValues(ProductEnums.TextDescType.values());

        putEnumValues(ProductEnums.BaseTradeItemFormat.values());

        putEnumValues(ProductEnums.ProductCategory.values());

        putEnumValues(ProductEnums.PeriodIndicatorEnum.values());

        putEnumValues(ProductEnums.BarcodeType.values());

        putEnumValues(ProductEnums.SeasonCode.values());

        putEnumValues(ProductEnums.ProductType.values());

        putEnumValues(ProductEnums.AssortmentListType.values());

        putEnumValues(ProductEnums.DemandPlanningStatus.values());

        putEnumValues(ProductEnums.CatchweightType.values());

        putEnumValues(ProductEnums.ColourChart.values());

        putEnumValues(ProductEnums.BoxedHanging.values());

        putEnumValues(StoreDisplaySales.DisplayMethod.values());

        putEnumValues(StoreDisplaySales.HospStkMoveType.values());

        putEnumValues(DeliveryMethodEnums.DeliveryType.values());

        putEnumValues(DeliveryMethodEnums.FutureDeliveryType.values());

        putEnumValues(BomUnitQuantityEnum.values());

        putEnumValues(ProductGroups.OrderType.values());

        putEnumValues(HazardousMaterialDescriptionEnum.values());

        putEnumValues(RecordTypeEnum.values());

        putEnumValues(RecordTypeDescriptionEnum.values());

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initializeEnumValues();
    }
}
