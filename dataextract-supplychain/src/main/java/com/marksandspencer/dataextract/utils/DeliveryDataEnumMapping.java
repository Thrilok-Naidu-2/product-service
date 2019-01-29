package com.marksandspencer.dataextract.utils;

import com.marksandspencer.dataextract.domain.DeliveryMethodEnums.DeliveryType;
import com.marksandspencer.dataextract.domain.DeliveryMethodEnums.FutureDeliveryType;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

/**
 * Created by 1262655 on 1/29/2019.
 */
public class DeliveryDataEnumMapping {

    private static final Map<Class, Map<String, ? extends EnumCustomConvertable>> CONSTANTS = new HashMap<>();

    static {
        CONSTANTS.put(DeliveryType.class,
                stream(DeliveryType.values()).collect(toMap(DeliveryType::value, Function.identity())));

        CONSTANTS.put(FutureDeliveryType.class,
                stream(FutureDeliveryType.values()).collect(toMap(FutureDeliveryType::value, Function.identity())));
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
