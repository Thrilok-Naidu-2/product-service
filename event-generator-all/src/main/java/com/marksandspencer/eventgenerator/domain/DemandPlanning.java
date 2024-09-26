package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.eventgenerator.domain.enums.ProductEnums;
import com.marksandspencer.eventgenerator.utils.CustomLocalDateEpochDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class DemandPlanning {


    @JsonProperty
    private String country;

    @JsonProperty("demandPlanningStatus")
    private ProductEnums.DemandPlanningStatus status;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate activationDate;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate activeForOrderingStart;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate activeForOrderingEnd;

    @JsonProperty
    private String salesProfile;

    @JsonProperty
    private String salesProfileDesc;

    public LocalDate getActiveForOrderingEnd() {
        return activeForOrderingEnd;
    }

    public void setActiveForOrderingEnd(final LocalDate activeForOrderingEnd) {
        this.activeForOrderingEnd = activeForOrderingEnd;
    }

    public LocalDate getActiveForOrderingStart() {
        return activeForOrderingStart;
    }

    public void setActiveForOrderingStart(final LocalDate activeForOrderingStart) {
        this.activeForOrderingStart = activeForOrderingStart;
    }

    public LocalDate getActivationDate() {
        return activationDate;
    }

    public void setActivationDate(final LocalDate activationDate) {
        this.activationDate = activationDate;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public ProductEnums.DemandPlanningStatus getStatus() {
        return status;
    }

    public void setStatus(final ProductEnums.DemandPlanningStatus status) {
        this.status = status;
    }

    public String getSalesProfile() {
        return salesProfile;
    }

    public void setSalesProfile(String salesProfile) {
        this.salesProfile = salesProfile;
    }

    public String getSalesProfileDesc() {
        return salesProfileDesc;
    }

    public void setSalesProfileDesc(String salesProfileDesc) {
        this.salesProfileDesc = salesProfileDesc;
    }

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("DemandPlanning{");
        sb.append("country='").append(country).append('\'');
        sb.append(", status=").append(status);
        sb.append(", activationDate=").append(activationDate);
        sb.append(", salesProfile='").append(salesProfile).append('\'');
        sb.append(", salesProfileDesc='").append(salesProfileDesc).append('\'');
        sb.append(", activeForOrderingStart='").append(activeForOrderingStart).append('\'');
        sb.append(", activeForOrderingEnd='").append(activeForOrderingEnd).append('\'');

        sb.append('}');
        return sb.toString();
    }
}

