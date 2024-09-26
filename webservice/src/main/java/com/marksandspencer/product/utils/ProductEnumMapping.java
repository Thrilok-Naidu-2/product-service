package com.marksandspencer.product.utils;

import com.marksandspencer.product.domain.DeliveryMethodEnums;
import com.marksandspencer.product.domain.ProductEnums;
import com.marksandspencer.product.domain.ProductGroups;
import com.marksandspencer.product.domain.StoreDisplaySales;
import com.marksandspencer.product.enums.BomUnitQuantityEnum;
import com.marksandspencer.product.enums.HazardousMaterialDescriptionEnum;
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

        putEnumValues(ProductEnums.ProductType.values());

        putEnumValues(ProductEnums.AssortmentListType.values());

        putEnumValues(ProductEnums.Status.values());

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

        putEnumValues(ProductEnums.RecordTypeDescription.values());


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initializeEnumValues();
    }
}
