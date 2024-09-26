package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.product.enums.HazardousMaterialDescriptionEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductProperties {

    @JsonProperty
    @Schema(description = "Defines whether the product is purchased boxed or hanging. Mapped from I0016/Article/TransportationGroup -  Z001= Boxed, Z002= Hanging, Z003 = FreightBoxStandardHanging, Z004 = StandardBoxDisplayHanging, Z005 = Foods")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductEnums.BoxedHanging boxedHanging;

    @JsonProperty
    @Schema(description = "Defines whether the product has been custom made for customer. True implies it is custom made. mapped from I0016/Article/CustomMadeInd. 'X' or 'x' is yes, blank or anything else is no")
    private Boolean customMade;

    @JsonProperty
    @Schema(description = "Supply chain type is a field  used to determine the type of supply chain network to which an article is associated with and the network through it is routed across the M&S supply chain. This needs to me mapped to I0016/ArticleHeader/Article/SupplyChainType")
    private String supplyChainType;

    @JsonProperty
    @Schema(description = "United Nations (UN) number used to identify hazardous chemicals or classes of hazardous materials worldwide. UN ID's are of four digit number and the values with preceeding zero's from source has to be ignored. Mapped from I0016/Article/HazardArticleNo")
    private String hazardousMaterialNumber;

    @JsonProperty
    @Schema(description = "Description of hazardous material is mapped from I0016/Article/HazardArticleNo - 1263= Nail Polish Class 3, 1266= Perfume Class 3, 1479= Oxidising, 1950= Aerosol, 1973= Harmful / Irritant, 3164= Highly Flammable, 3260= Corrosive, 3481= Lithium Ion batteries")
    private HazardousMaterialDescriptionEnum hazardousMaterialDescription;

    public String getHazardousMaterialNumber() {
        return hazardousMaterialNumber;
    }

    public void setHazardousMaterialNumber(String hazardousMaterialNumber) {
        this.hazardousMaterialNumber = hazardousMaterialNumber;
    }

    public HazardousMaterialDescriptionEnum getHazardousMaterialDescription() {
        return hazardousMaterialDescription;
    }

    public void setHazardousMaterialDescription(HazardousMaterialDescriptionEnum hazardousMaterialDescription) {
        this.hazardousMaterialDescription = hazardousMaterialDescription;
    }

    public ProductEnums.BoxedHanging getBoxedHanging() {
        return boxedHanging;
    }

    public void setBoxedHanging(ProductEnums.BoxedHanging boxedHanging) {
        this.boxedHanging = boxedHanging;
    }

    public Boolean getCustomMade() {
        return customMade;
    }

    public void setCustomMade(Boolean customMade) {
        this.customMade = customMade;
    }


    public String getSupplyChainType() {
        return supplyChainType;
    }

    public void setSupplyChainType(String supplyChainType) {
        this.supplyChainType = supplyChainType;
    }

    @Override
    public String toString() {
        return "ProductProperties{"
                + "boxedHanging='" + boxedHanging + '\''
                + ", customMade='" + customMade + '\''
                + ", supplyChainType='" + supplyChainType + '\''
                + ", hazardousMaterialNumber='" + hazardousMaterialNumber + '\''
                + ", hazardousMaterialDescription='" + hazardousMaterialDescription + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductProperties productProperties = (ProductProperties) object;

        return new EqualsBuilder()
                .append(boxedHanging, productProperties.boxedHanging)
                .append(customMade, productProperties.customMade)
                .append(supplyChainType, productProperties.supplyChainType)
                .append(hazardousMaterialNumber, productProperties.hazardousMaterialNumber)
                .append(hazardousMaterialDescription, productProperties.hazardousMaterialDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(boxedHanging)
                .append(customMade)
                .append(supplyChainType)
                .append(hazardousMaterialNumber)
                .append(hazardousMaterialDescription)
                .toHashCode();
    }
}
