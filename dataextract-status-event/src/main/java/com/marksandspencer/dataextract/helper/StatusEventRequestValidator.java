package com.marksandspencer.dataextract.helper;

import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class StatusEventRequestValidator {

    public static final String[] VALID_STATUSES = new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "ND"};

    public static final boolean isValidProductStatus(final String status) {
        if (!Arrays.asList(VALID_STATUSES).contains(status)) {
            throw new RuntimeException(status + " is not a valid product status");
        }
        return true;
    }

}
