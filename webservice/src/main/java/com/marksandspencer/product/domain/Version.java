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
import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Version {

    @JsonProperty
    @Schema(description = "Defines version of the consumable product in case multiple versions are available. For foods in the default version 0 copy the record where repStartDate =< current date, and repStartDate is the nearest to currentDate to be a Version 0 record.")
    private Integer version;

    @JsonProperty
    @Schema(description = "The depth of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UOM/Length, where UOM.UoM = Article.BaseUoM")
    private String depth;

    @JsonProperty
    @Schema(description = "The height of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UOM/Height, where UOM.UoM = Article.BaseUoM")
    private String height;

    @JsonProperty
    @Schema(description = "The width of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UOM/Width, where UOM.UoM = Article.BaseUoM")
    private String width;

    @JsonProperty
    @Schema(description = "ISO 3 digit dimension code for height, width, depth ISO A list of the current internationally agreed ISO codes from the UN Economic Commission for Europe (WP.4 Trade Facilitation Recommendations, Recommendation 20), these can be viewed directly on the link http://www.unece.org/cefact/codesfortrade/codes_index.htm Unit Of Measure 2 Code. Mapped from I0016/ArticleHeader/Article/UOM/UoDISO, where UOM.UoM = Article.BaseUoM")
    private String unitsOfDimension;

    @JsonProperty
    @Schema(description = "The weight of a given product. This is used to determine how products are to be displayed. Mapped from I0016/ArticleHeader/Article/UOM/volume, where UOM.UoM = Article.BaseUoM")
    private String volume;

    @JsonProperty
    @Schema(description = "ISO 3 digit dimension code for volume (ISO A list of the current internationally agreed ISO codes from the UN Economic Commission for Europe (WP.4 Trade Facilitation Recommendations, Recommendation 20), these can be viewed directly on the link http://www.unece.org/cefact/codesfortrade/codes_index.htm Unit Of Measure 2 Code ). Mapped from I0016/ArticleHeader/Article/UOM/VolumeUoMISO, where UOM.UoM = Article.BaseUoM")
    private String unitsOfVolume;

    @JsonProperty
    @Schema(description = "Used to identify the gross weight of the trade item. The gross weight includes all packaging materials of the trade item. Mapped from I0016/ArticleHeader/Article/UOM/GrossWeight, where UOM.UoM = Article.BaseUoM")
    private String grossWeight;

    @JsonProperty
    @Schema(description = "Used to identify the net weight of the trade item. Net weight excludes any packaging materials - This can be the weight of a product including the fluid use to preserve it - e.g. the vinegar and onions in pickled onions."
            + "This is used as the GrossContents for comparative pricing I0016/Article/FoodsUnitWeight/UnitNetWeight with the date range covering the date, where the /FoodsUnitWeight/Site attribute is blank")
    private Integer unitNetWeight;

    @JsonProperty
    @Schema(description = "The weight of the trade item when drained of its liquid. For example 225 grm, Jar of pickles in vinegar it would be the 180gm of pickles. This is used as the NetContents for comparative pricing. "
            + "Has to be associated with a valid UoM. Mapped from I0016/Article/FoodsUnitWeight/PackNetContent with the date range covering the date, where the /FoodsUnitWeight/Site attribute is blank")
    private Integer drainedWeight;

    @JsonProperty
    @Schema(description = "ISO 3 digit dimension code for weight (ISO Unit Of Measure 2 Code A list of the current internationally agreed ISO codes from the UN Economic Commission for Europe (WP.4 Trade Facilitation Recommendations, Recommendation 20), these can be viewed directly on the link http://www.unece.org/cefact/codesfortrade/codes_index.htm). Mapped from I0016/ArticleHeader/Article/UOM/WeightUoMISO, where UOM.UoM = Article.BaseUoM")
    private String unitsOfWeight;

    @JsonProperty
    @Schema(description = "A product may have multiple barcodes. The length of the barcode is determined by the barcode category. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNo where UOM.UoM = Article.BaseUoM.")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Barcodes barcodes;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ComparativePricing comparativePricing;



    @JsonProperty
    @Schema(description = "Start date from which this version is valid for ordering and replenishment, if there are more than a single version. "
            + "Mapped from I0016/Article/FoodsUnitWeight/StartDate where site is blank. As this is entered within SAP with no data entry validation, we can have data errors. "
            + "Therefore following the approach of for now, we take the first record, and then the next record where the start date > end date of first record. All records that fail this are logged and follow that process until all lines have been read.")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate repStartDate;

    @JsonProperty
    @Schema(description = "End date until this version is valid for ordering and replenishment, if there are more than a single version. Mapped from I0016/Article/FoodsUnitWeight/EndDate with the date range where site is blank")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate repEndDate;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getDepth() {
        return depth;
    }

    public void setDepth(String depth) {
        this.depth = depth;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public String getUnitsOfDimension() {
        return unitsOfDimension;
    }

    public void setUnitsOfDimension(String unitsOfDimension) {
        this.unitsOfDimension = unitsOfDimension;
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public String getUnitsOfVolume() {
        return unitsOfVolume;
    }

    public void setUnitsOfVolume(String unitsOfVolume) {
        this.unitsOfVolume = unitsOfVolume;
    }

    public String getGrossWeight() {
        return grossWeight;
    }

    public void setGrossWeight(String grossWeight) {
        this.grossWeight = grossWeight;
    }

    public Integer getUnitNetWeight() {
        return unitNetWeight;
    }

    public void setUnitNetWeight(Integer unitNetWeight) {
        this.unitNetWeight = unitNetWeight;
    }

    public Integer getDrainedWeight() {
        return drainedWeight;
    }

    public void setDrainedWeight(Integer drainedWeight) {
        this.drainedWeight = drainedWeight;
    }

    public String getUnitsOfWeight() {
        return unitsOfWeight;
    }

    public void setUnitsOfWeight(String unitsOfWeight) {
        this.unitsOfWeight = unitsOfWeight;
    }

    public Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(Barcodes barcodes) {
        this.barcodes = barcodes;
    }

    public ComparativePricing getComparativePricing() {
        return comparativePricing;
    }

    public void setComparativePricing(ComparativePricing comparativePricing) {
        this.comparativePricing = comparativePricing;
    }


    public LocalDate getRepStartDate() {
        return repStartDate;
    }

    public void setRepStartDate(final LocalDate repStartDate) {
        this.repStartDate = repStartDate;
    }

    public LocalDate getRepEndDate() {
        return repEndDate;
    }

    public void setRepEndDate(final LocalDate repEndDate) {
        this.repEndDate = repEndDate;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Version version1 = (Version) object;

        return new EqualsBuilder()
                .append(version, version1.version)
                .append(unitNetWeight, version1.unitNetWeight)
                .append(drainedWeight, version1.drainedWeight)
                .append(unitsOfWeight, version1.unitsOfWeight)
                .append(depth, version1.depth)
                .append(height, version1.height)
                .append(width, version1.width)
                .append(unitsOfDimension, version1.unitsOfDimension)
                .append(volume, version1.volume)
                .append(unitsOfVolume, version1.unitsOfVolume)
                .append(grossWeight, version1.grossWeight)
                .append(version, version1.version)
                .append(comparativePricing, version1.comparativePricing)
                .append(repStartDate, version1.repStartDate)
                .append(repEndDate, version1.repEndDate)
                 .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(version)
                .append(depth)
                .append(height)
                .append(width)
                .append(unitsOfDimension)
                .append(volume)
                .append(unitsOfVolume)
                .append(grossWeight)
                .append(unitNetWeight)
                .append(drainedWeight)
                .append(unitsOfWeight)
                .append(barcodes)
                .append(comparativePricing)
                .append(repStartDate)
                .append(repEndDate)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Version{"
                + "version=" + version
                + ", depth='" + depth + '\''
                + ", height='" + height + '\''
                + ", width='" + width + '\''
                + ", unitsOfDimension='" + unitsOfDimension + '\''
                + ", volume='" + volume + '\''
                + ", unitsOfVolume='" + unitsOfVolume + '\''
                + ", grossWeight='" + grossWeight + '\''
                + ", unitNetWeight=" + unitNetWeight
                + ", drainedWeight=" + drainedWeight
                + ", unitsOfWeight=" + unitsOfWeight
                + ", barcodes=" + barcodes
                + ", comparativePricing=" + comparativePricing
                + ", repStartDate=" + repStartDate
                + ", repEndDate=" + repEndDate
                + '}';
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class Barcodes {

        @JsonProperty
        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UoM/EAN/IntlArticleNoCat where UoM is the baseUoM. Z3 is Short Code")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> shortCode;

        @JsonProperty
        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. Z4, Z5, Z6, Z7, Z8, ZE, ZI, ZV are EAN 13")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean13;

        @JsonProperty
        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. ZB, ZC are EAN 8")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean8;

        @JsonProperty
        @Schema(description = "Defines the UPC. Mapping is from I0016/ArticleHeader/Article/UOM/EAN.IntlArticleNo when I0016/ArticleHeader/Article/UOM/EAN. IntlArticleNoCat is one of Z1, Z2, Z9, ZA, ZF.")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> upc;

        @JsonProperty
        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. ZD is UPC-A")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> upcA;

        public List<String> getShortCode() {
            return shortCode;
        }

        public void setShortCode(List<String> shortCode) {
            this.shortCode = shortCode;
        }

        public List<String> getEan13() {
            return ean13;
        }

        public void setEan13(List<String> ean13) {
            this.ean13 = ean13;
        }

        public List<String> getEan8() {
            return ean8;
        }

        public void setEan8(List<String> ean8) {
            this.ean8 = ean8;
        }

        public List<String> getUpc() {
            return upc;
        }

        public void setUpc(List<String> upc) {
            this.upc = upc;
        }

        public List<String> getUpcA() {
            return upcA;
        }

        public void setUpcA(List<String> upcA) {
            this.upcA = upcA;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            Barcodes barcodes = (Barcodes) object;

            return new EqualsBuilder()
                    .append(shortCode, barcodes.shortCode)
                    .append(ean13, barcodes.ean13)
                    .append(ean8, barcodes.ean8)
                    .append(upc, barcodes.upc)
                    .append(upcA, barcodes.upcA)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(shortCode)
                    .append(ean13)
                    .append(ean8)
                    .append(upc)
                    .append(upcA)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("shortCode", shortCode)
                    .append("ean13", ean13)
                    .append("ean8", ean8)
                    .append("upc", upc)
                    .append("upcA", upcA)
                    .toString();
        }
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class ComparativePricing {

        @JsonProperty
        @Schema(description = "The amount of units used in comparative pricing of the comparative pricing of the product (e.g. 100ml). Mapped from I0016/ArticleHeader/Article/CompPriceUnit")
        private Double value;

        @JsonProperty
        @Schema(description = "3 digit ISO value to define the units of dimension for the comparative pricing (e.g. millilitres) (ISO Unit Of Measure 2 Code A list of the current internationally agreed ISO codes from the UN Economic Commission for Europe (WP.4 Trade Facilitation Recommendations, Recommendation 20), these can be viewed directly on the link http://www.unece.org/cefact/codesfortrade/codes_index.htm). Mapped from I0016/ArticleHeader/Article/ContentUnitISO")
        private String unitsOfComparison;

        public Double getValue() {
            return value;
        }

        public void setValue(Double value) {
            this.value = value;
        }

        public String getUnitsOfComparison() {
            return unitsOfComparison;
        }

        public void setUnitsOfComparison(String unitsOfComparison) {
            this.unitsOfComparison = unitsOfComparison;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            ComparativePricing that = (ComparativePricing) object;

            return new EqualsBuilder()
                    .append(value, that.value)
                    .append(unitsOfComparison, that.unitsOfComparison)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(value)
                    .append(unitsOfComparison)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "ComparativePricing{"
                    + "value=" + value
                    + ", unitsOfComparison='" + unitsOfComparison + '\''
                    + '}';
        }
    }

}
