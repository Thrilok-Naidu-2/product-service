package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum EventTypeEnum {

    CREATE("CREATE"),
    UPDATE("UPDATE"),
    DELETE("DELETE");

    private String value;

    private static final Map<String, EventTypeEnum> CONSTANTS = new HashMap<>(3);

    static {
        for (EventTypeEnum eventTypeEnum : values()) {
            CONSTANTS.put(eventTypeEnum.value, eventTypeEnum);
        }
    }

    EventTypeEnum(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of EventTypeEnum types to the enum.
     *
     * @param value
     *         string name of the state
     * @return State enum matching the EventTypeEnum type
     */
    @JsonCreator
    public static EventTypeEnum fromValue(final String value) {
        final EventTypeEnum constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

    @Override
    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
    }
}
