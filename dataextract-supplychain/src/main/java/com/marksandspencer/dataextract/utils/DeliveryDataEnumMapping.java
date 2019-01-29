package com.marksandspencer.dataextract.utils;

import com.marksandspencer.dataextract.domain.DeliveryMethodEnums.DeliveryType;
import com.marksandspencer.dataextract.domain.DeliveryMethodEnums.FutureDeliveryType;
import com.marksandspencer.utils.enumconverters.EnumMapping;

import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

/**
 * Created by 1262655 on 1/29/2019.
 */
public class DeliveryDataEnumMapping implements EnumMapping {

    static {
        CONSTANTS.put(DeliveryType.class,
                stream(DeliveryType.values()).collect(toMap(DeliveryType::value, Function.identity())));

        CONSTANTS.put(FutureDeliveryType.class,
                stream(FutureDeliveryType.values()).collect(toMap(FutureDeliveryType::value, Function.identity())));
    }

}
