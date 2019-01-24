package com.marksandspencer.extractor.utils;

import com.marksandspencer.extractor.domain.persistence.DeliveryMethodEnums.FutureDeliveryType;
import com.marksandspencer.extractor.domain.persistence.DeliveryMethodEnums.DeliveryType;

import com.marksandspencer.extractor.domain.persistence.ProductEnums.ProductCategory;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.PeriodIndicatorEnum;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.DemandPlanningStatus;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.ColourChart;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.CatchweightType;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.BoxedHanging;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.AssortmentListType;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.BarcodeType;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.BaseTradeItemFormat;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.SeasonCode;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.ProductType;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.TextDescType;


import com.marksandspencer.extractor.domain.persistence.ProductGroups.OrderType;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales.HospStkMoveType;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales.DisplayMethod;

import com.marksandspencer.extractor.enums.BomUnitQuantityEnum;


import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

public class EnumMapping {
	private static final Map<Class, Map<String, ? extends EnumCustomConvertable>> CONSTANTS = new HashMap<>();

	static {
		CONSTANTS.put(ProductCategory.class,
				stream(ProductCategory.values()).collect(toMap(ProductCategory::value, Function.identity())));

		CONSTANTS.put(TextDescType.class,
				stream(TextDescType.values()).collect(toMap(TextDescType::value, Function.identity())));

		CONSTANTS.put(ProductType.class,
				stream(ProductType.values()).collect(toMap(ProductType::value, Function.identity())));

		CONSTANTS.put(SeasonCode.class,
				stream(SeasonCode.values()).collect(toMap(SeasonCode::value, Function.identity())));

		CONSTANTS.put(BaseTradeItemFormat.class,
				stream(BaseTradeItemFormat.values()).collect(toMap(BaseTradeItemFormat::value, Function.identity())));

		CONSTANTS.put(AssortmentListType.class,
				stream(AssortmentListType.values()).collect(toMap(AssortmentListType::value, Function.identity())));

		CONSTANTS.put(BarcodeType.class,
				stream(BarcodeType.values()).collect(toMap(BarcodeType::value, Function.identity())));

		CONSTANTS.put(BoxedHanging.class,
				stream(BoxedHanging.values()).collect(toMap(BoxedHanging::value, Function.identity())));

		CONSTANTS.put(CatchweightType.class,
				stream(CatchweightType.values()).collect(toMap(CatchweightType::value, Function.identity())));

		CONSTANTS.put(ColourChart.class,
				stream(ColourChart.values()).collect(toMap(ColourChart::value, Function.identity())));

		CONSTANTS.put(DemandPlanningStatus.class,
				stream(DemandPlanningStatus.values()).collect(toMap(DemandPlanningStatus::value, Function.identity())));

		CONSTANTS.put(PeriodIndicatorEnum.class,
				stream(PeriodIndicatorEnum.values()).collect(toMap(PeriodIndicatorEnum::value, Function.identity())));

		CONSTANTS.put(DeliveryType.class,
				stream(DeliveryType.values()).collect(toMap(DeliveryType::value, Function.identity())));

		CONSTANTS.put(FutureDeliveryType.class,
				stream(FutureDeliveryType.values()).collect(toMap(FutureDeliveryType::value, Function.identity())));

		CONSTANTS.put(OrderType.class,
				stream(OrderType.values()).collect(toMap(OrderType::value, Function.identity())));

		CONSTANTS.put(DisplayMethod.class,
				stream(DisplayMethod.values()).collect(toMap(DisplayMethod::value, Function.identity())));

		CONSTANTS.put(HospStkMoveType.class,
				stream(HospStkMoveType.values()).collect(toMap(HospStkMoveType::value, Function.identity())));

		CONSTANTS.put(BomUnitQuantityEnum.class,
				stream(BomUnitQuantityEnum.values()).collect(toMap(BomUnitQuantityEnum::value, Function.identity())));

	}

	public static <T> T getEnum(Class<T> enumType, String value) {
		if (value == null) {
			return null;
		}
		final T enumObject = (T) CONSTANTS.get(enumType).get(value);
		if (enumObject == null) {
			throw new IllegalArgumentException(value);
		} else {
			return enumObject;
		}
	}
}
