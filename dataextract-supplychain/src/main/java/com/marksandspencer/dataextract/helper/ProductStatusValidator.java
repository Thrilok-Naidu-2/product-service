package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.exception.InvalidStatusCodeException;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

public class ProductStatusValidator {

    private final String regex = "01|02|03|04|05|06|07|08";

    public void validateStatusCode(String status) {
        if (StringUtils.isBlank(status)) {
            return;
        }

        boolean isValid = Arrays.stream(status.split(",")).map(String::trim)
                .filter(s -> !s.isEmpty())
                .allMatch(s -> s.matches(regex));

        if (!isValid) {
            throw new InvalidStatusCodeException("There are invalid status codes in the request, status: " + status);

        }
    }

}


