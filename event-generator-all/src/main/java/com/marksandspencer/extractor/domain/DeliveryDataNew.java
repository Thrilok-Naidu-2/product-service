package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;



@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DeliveryDataNew {

    @JsonProperty
    private String deliveryMethod;

    @JsonProperty
    private DeliveryMethodEnums.DeliveryType delMethDesc;


    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }


    public DeliveryMethodEnums.DeliveryType getDelMethDesc() {
        return delMethDesc;
    }

    public void setDelMethDesc(DeliveryMethodEnums.DeliveryType delMethDesc) {
        this.delMethDesc = delMethDesc;
    }


    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final DeliveryDataNew deliverydata = (DeliveryDataNew) o;

        return new EqualsBuilder()
                .append(deliveryMethod, deliverydata.deliveryMethod)
                .append(delMethDesc, deliverydata.delMethDesc)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(deliveryMethod)
                .append(delMethDesc)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("deliveryMethod", deliveryMethod)
                .append("delMethDesc", delMethDesc)
                .toString();
    }
}

