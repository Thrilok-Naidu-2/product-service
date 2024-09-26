package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Pack {

    @JsonProperty
    private String packID;

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Pack pack = (Pack) object;

        return packID != null ? packID.equals(pack.packID) : pack.packID == null;
    }

    @Override
    public int hashCode() {
        return packID != null ? packID.hashCode() : 0;
    }

    public String getPackID() {

        return packID;
    }

    public void setPackID(String packID) {
        this.packID = packID;
    }

    @Override
    public String toString() {
        return "Pack{"
                + "packID='" + packID + '\''
                + '}';
    }
}