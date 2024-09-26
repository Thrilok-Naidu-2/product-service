package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class DeliveryData {
    @JsonProperty
    @Schema(description = "Defines the future delivery method for foods, which is active on the deliveryMethod data. This is tactical and will be reworked when a SupplyOrder domain is ready. Mapped from I0016/ArticleHeader/Article/StorageConditions")
    private String deliveryMethod;

    @JsonProperty
    @Schema(description = "Static mapping to the deliveryMethod A = AMBIENT, B = REPLENISHMENT 2, C = COLD CHAIN, D = DIRECT VIA DEPOT 2, F = FROZEN, G = HORT AMBIENT, H = DIRECT VIA DEPOT, "
            + "L = LONG LIFE AMBIENT, R = REPLENISHMENT, S = PICK AND PACK, T = ENGLISH MILK, W = LONG LIFE AMBIENT 2, X = AMBIENT ORDERING, Y = COLD CHAIN ORDERING, ND = NOT DEFINED")
    private DeliveryMethodEnums.DeliveryType delMethDesc;

    @JsonProperty
    @Schema(description = "Defines the future delivery method for foods, which is active on the deliveryMethod data. This is tactical and will be reworked when a SupplyOrder domain is ready. Mapped from I0016/ArticleHeader/Article/DeliveryMethod")
    private String futureDeliveryMethod;

    @JsonProperty
    @Schema(description = "Static mapping to the futureDeliveryMethod A = AMBIENT, B = REPLENISHMENT 2, C = COLD CHAIN, D = DIRECT VIA DEPOT 2, F = FROZEN, G = HORT AMBIENT, H = DIRECT VIA DEPOT, "
            + "L = LONG LIFE AMBIENT, R = REPLENISHMENT, S = PICK AND PACK, T = ENGLISH MILK, W = LONG LIFE AMBIENT 2, X = AMBIENT ORDERING, Y = COLD CHAIN ORDERING, ND = NOT DEFINED")
    private DeliveryMethodEnums.FutureDeliveryType futDelMethDesc;

    @JsonProperty
    @Schema(description = "Date at which the future Delivery Method becomes active. Mapped from I0016/ArticleHeader/Article/DeliveryMethodStartDate")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate futDelMethDate;

    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public String getFutureDeliveryMethod() {
        return futureDeliveryMethod;
    }

    public void setFutureDeliveryMethod(String futureDeliveryMethod) {
        this.futureDeliveryMethod = futureDeliveryMethod;
    }

    public LocalDate getFutDelMethDate() {
        return futDelMethDate;
    }

    public void setFutDelMethDate(LocalDate futDelMethDate) {
        this.futDelMethDate = futDelMethDate;
    }

    public DeliveryMethodEnums.DeliveryType getDelMethDesc() {
        return delMethDesc;
    }

    public void setDelMethDesc(DeliveryMethodEnums.DeliveryType delMethDesc) {
        this.delMethDesc = delMethDesc;
    }

    public DeliveryMethodEnums.FutureDeliveryType getFutDelMethDesc() {
        return futDelMethDesc;
    }

    public void setFutDelMethDesc(DeliveryMethodEnums.FutureDeliveryType futDelMethDesc) {
        this.futDelMethDesc = futDelMethDesc;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final DeliveryData deliverydata = (DeliveryData) object;

        return new EqualsBuilder()
                .append(deliveryMethod, deliverydata.deliveryMethod)
                .append(delMethDesc, deliverydata.delMethDesc)
                .append(futureDeliveryMethod, deliverydata.futureDeliveryMethod)
                .append(futDelMethDesc, deliverydata.futDelMethDesc)
                .append(futDelMethDate, deliverydata.futDelMethDate)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(deliveryMethod)
                .append(delMethDesc)
                .append(futureDeliveryMethod)
                .append(futDelMethDesc)
                .append(futDelMethDate)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("deliveryMethod", deliveryMethod)
                .append("delMethDesc", delMethDesc)
                .append("futureDeliveryMethod", futureDeliveryMethod)
                .append("futDelMethDesc", futDelMethDesc)
                .append("futDelMethDate", futDelMethDate)
                .toString();
    }
}
