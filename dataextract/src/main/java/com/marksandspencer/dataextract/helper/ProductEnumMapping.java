package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductEnums;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Arrays.stream;

import static java.util.stream.Collectors.toMap;

public class ProductEnumMapping {

	private static final Map<Class, Map<String, ? extends EnumCustomConvertable>> CONSTANTS = new HashMap<>();

	static {
		CONSTANTS.put(ProductEnums.ProductCategory.class,
				stream(ProductEnums.ProductCategory.values()).collect(toMap(ProductEnums.ProductCategory::value, Function.identity())));

		CONSTANTS.put(ProductEnums.TextDescType.class,
				stream(ProductEnums.TextDescType.values()).collect(toMap(ProductEnums.TextDescType::value, Function.identity())));

		CONSTANTS.put(ProductEnums.ProductType.class,
				stream(ProductEnums.ProductType.values()).collect(toMap(ProductEnums.ProductType::value, Function.identity())));

		CONSTANTS.put(ProductEnums.SeasonCode.class,
				stream(ProductEnums.SeasonCode.values()).collect(toMap(ProductEnums.SeasonCode::value, Function.identity())));

		CONSTANTS.put(ProductEnums.BaseTradeItemFormat.class,
				stream(ProductEnums.BaseTradeItemFormat.values()).collect(toMap(ProductEnums.BaseTradeItemFormat::value, Function.identity())));

		CONSTANTS.put(ProductEnums.AssortmentListType.class,
				stream(ProductEnums.AssortmentListType.values()).collect(toMap(ProductEnums.AssortmentListType::value, Function.identity())));


		CONSTANTS.put(ProductEnums.BoxedHanging.class,
				stream(ProductEnums.BoxedHanging.values()).collect(toMap(ProductEnums.BoxedHanging::value, Function.identity())));

		CONSTANTS.put(ProductEnums.CatchweightType.class,
				stream(ProductEnums.CatchweightType.values()).collect(toMap(ProductEnums.CatchweightType::value, Function.identity())));

		CONSTANTS.put(ProductEnums.ColourChart.class,
				stream(ProductEnums.ColourChart.values()).collect(toMap(ProductEnums.ColourChart::value, Function.identity())));

		CONSTANTS.put(ProductEnums.Status.class,
				stream(ProductEnums.Status.values()).collect(toMap(ProductEnums.Status::value, Function.identity())));

		CONSTANTS.put(ProductEnums.PeriodIndicatorEnum.class,
				stream(ProductEnums.PeriodIndicatorEnum.values()).collect(toMap(ProductEnums.PeriodIndicatorEnum::value, Function.identity())));

	}
}
