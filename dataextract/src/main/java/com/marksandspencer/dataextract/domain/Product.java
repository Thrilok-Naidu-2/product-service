package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "lastUpdatedSource",
        "productDescriptions",
        "productCategory",
        "parentProductId",
        "legacyProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "brandId",
        "brandDesc",
        "assortmentListType",
        "productType",
        "strokeNumber",
        "barcodeIndicator",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "alcoholPercentage",
        "productRestrictions",
        "customs",
        "size",
        "legacySize",
        "colours",
        "ecomExclusive",
        "season",
        "baseTradeItemFormat",
        "version",
        "tax",
        "groups",
        "strokeDesc",
        "storeDisplaySales",
        "hierarchies",
        "freshChilled",
        "suspendedDate",
        "suppliers",
        "properties",
        "productHierarchies"
        })
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    private String parentProductId;

    @JsonProperty
    private String legacyProductId;

    @JsonProperty
    private ProductEnums.ProductType productType;

    @JsonProperty
    private String merchandiseCat;

    @JsonProperty
    private ProductEnums.ProductCategory productCategory;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    private Barcodes barcodes;

    @JsonProperty
    private String status;

    @JsonProperty
    private String brandId;

    @JsonProperty
    private String brandDesc;

    @JsonProperty
    private ProductEnums.AssortmentListType assortmentListType;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourCode;

    @JsonProperty
    private Boolean barcodeIndicator;

    @JsonProperty
    private String colourDesc;

    @JsonProperty
    private Customs customs;

    @JsonProperty
    private List<Description> productDescriptions;

    @JsonProperty
    private ConsumerInformation consumerInformation;

    @JsonProperty
    private ProductRestrictions productRestrictions;

    @JsonProperty
    private Size size;

    @JsonProperty
    private LegacySize legacySize;

    private List<Colour> colours;

    @JsonProperty
    private Season season;

    @JsonProperty
    @Field("isEcomExclusive")
    private Boolean ecomExclusive;

    @JsonProperty
    private ProductLife productLife;

    @JsonProperty
    private ProductEnums.BaseTradeItemFormat baseTradeItemFormat;

    @JsonProperty
    private List<DemandPlanning> demandPlanning;

    @JsonProperty
    private List<Version> version;

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    @JsonProperty
    private ProductGroups groups;

    @JsonProperty
    private List<Tax> tax;

    @JsonProperty
    private List<StrokeDescription> strokeDesc;

    @JsonProperty
    private StoreDisplaySales storeDisplaySales;

    @JsonProperty
    private FreshChilled freshChilled;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate suspendedDate;

    @JsonProperty
    private List<Supplier> suppliers;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Pack> pack;

    @JsonProperty
    private ProductProperties properties;

    @JsonProperty
    private Hierarchies hierarchies;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<BillOfMaterial> boms;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ProductHierarchy> productHierarchies;

    @JsonIgnore
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public ProductEnums.BaseTradeItemFormat getBaseTradeItemFormat() {
        return baseTradeItemFormat;
    }

    public void setBaseTradeItemFormat(final ProductEnums.BaseTradeItemFormat baseTradeItemFormat) {
        this.baseTradeItemFormat = baseTradeItemFormat;
    }

    public Hierarchies getHierarchies() {
        return hierarchies;
    }

    public void setHierarchies(Hierarchies hierarchies) {
        this.hierarchies = hierarchies;
    }

    public List<Pack> getPack() {
        return pack;
    }

    public void setPack(List<Pack> pack) {
        this.pack = pack;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getParentProductId() {
        return parentProductId;
    }

    public void setParentProductId(final String parentProductId) {
        this.parentProductId = parentProductId;
    }

    public String getLegacyProductId() {
        return legacyProductId;
    }

    public void setLegacyProductId(final String legacyProductId) {
        this.legacyProductId = legacyProductId;
    }

    public ProductEnums.ProductType getProductType() {
        return productType;
    }

    public void setProductType(final ProductEnums.ProductType productType) {
        this.productType = productType;
    }

    public String getMerchandiseCat() {
        return merchandiseCat;
    }

    public void setMerchandiseCat(final String merchandiseCat) {
        this.merchandiseCat = merchandiseCat;
    }

    public ProductEnums.ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(final ProductEnums.ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public List<Description> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<Description> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Barcodes barcodes) {
        this.barcodes = barcodes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public String getBrandDesc() {
        return brandDesc;
    }

    public void setBrandDesc(String brandDesc) {
        this.brandDesc = brandDesc;
    }

    public String getStrokeNumber() {
        return strokeNumber;
    }

    public void setStrokeNumber(final String strokeNumber) {
        this.strokeNumber = strokeNumber;
    }

    public String getHierarchyLevel8() {
        return hierarchyLevel8;
    }

    public void setHierarchyLevel8(final String hierarchyLevel8) {
        this.hierarchyLevel8 = hierarchyLevel8;
    }

    public String getColourCode() {
        return colourCode;
    }

    public void setColourCode(final String colourCode) {
        this.colourCode = colourCode;
    }

    public Customs getCustoms() {
        return customs;
    }

    public void setCustoms(final Customs customs) {
        this.customs = customs;
    }

    public ConsumerInformation getConsumerInformation() {
        return consumerInformation;
    }

    public void setConsumerInformation(final ConsumerInformation consumerInformation) {
        this.consumerInformation = consumerInformation;
    }

    public ProductRestrictions getProductRestrictions() {
        return productRestrictions;
    }

    public void setProductRestrictions(final ProductRestrictions productRestrictions) {
        this.productRestrictions = productRestrictions;
    }

    public Size getSize() {
        return size;
    }

    public void setSize(final Size size) {
        this.size = size;
    }

    public String getColourDesc() {
        return colourDesc;
    }

    public void setColourDesc(final String colourDesc) {
        this.colourDesc = colourDesc;
    }

    public ProductEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final ProductEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public Boolean isBarcodeIndicator() {
        return barcodeIndicator;
    }

    public void setBarcodeIndicator(final Boolean barcodeIndicator) {
        this.barcodeIndicator = barcodeIndicator;
    }

    public Season getSeason() {
        return season;
    }

    public void setSeason(final Season season) {
        this.season = season;
    }

    public ProductLife getProductLife() {
        return productLife;
    }

    public void setProductLife(final ProductLife productLife) {
        this.productLife = productLife;
    }

    public List<DemandPlanning> getDemandPlanning() {
        return demandPlanning;
    }

    public void setDemandPlanning(List<DemandPlanning> demandPlanning) {
        this.demandPlanning = demandPlanning;
    }

    public ProductGroups getGroups() {
        return groups;
    }

    public void setGroups(ProductGroups groups) {
        this.groups = groups;
    }

    public List<Tax> getTax() {
        return tax;
    }

    public void setTax(List<Tax> tax) {
        this.tax = tax;
    }

    public StoreDisplaySales getStoreDisplaySales() {
        return storeDisplaySales;
    }

    public void setStoreDisplaySales(StoreDisplaySales storeDisplaySales) {
        this.storeDisplaySales = storeDisplaySales;
    }

    public FreshChilled getFreshChilled() {
        return freshChilled;
    }

    public void setFreshChilled(final FreshChilled freshChilled) {
        this.freshChilled = freshChilled;
    }

    public LocalDate getSuspendedDate() {
        return suspendedDate;
    }

    public void setSuspendedDate(final LocalDate suspendedDate) {
        this.suspendedDate = suspendedDate;
    }

    public LegacySize getLegacySize() {
        return legacySize;
    }

    public void setLegacySize(LegacySize legacySize) {
        this.legacySize = legacySize;
    }

    public List<Colour> getColours() {
        return colours;
    }

    public void setColours(List<Colour> colours) {
        this.colours = colours;
    }

    public ProductProperties getProperties() {
        return properties;
    }

    public void setProperties(ProductProperties properties) {
        this.properties = properties;
    }

    public List<BillOfMaterial> getBoms() {
        return boms;
    }

    public void setBoms(final List<BillOfMaterial> boms) {
        this.boms = boms;
    }

    public List<ProductHierarchy> getProductHierarchies() {
        return productHierarchies;
    }

    public void setProductHierarchies(List<ProductHierarchy> productHierarchies) {
        this.productHierarchies = productHierarchies;
    }

    public List<StrokeDescription> getStrokeDesc() {
        return strokeDesc;
    }

    public void setStrokeDesc(final List<StrokeDescription> strokeDesc) {
        this.strokeDesc = strokeDesc;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Product product = (Product) object;

        return new EqualsBuilder()
                .append(barcodeIndicator, product.barcodeIndicator)
                .append(ecomExclusive, product.ecomExclusive)
                .append(productId, product.productId)
                .append(parentProductId, product.parentProductId)
                .append(legacyProductId, product.legacyProductId)
                .append(productType, product.productType)
                .append(merchandiseCat, product.merchandiseCat)
                .append(productCategory, product.productCategory)
                .append(lastUpdatedSource, product.lastUpdatedSource)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(brandId, product.brandId)
                .append(brandDesc, product.brandDesc)
                .append(assortmentListType, product.assortmentListType)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .append(colourDesc, product.colourDesc)
                .append(customs, product.customs)
                .append(productDescriptions, product.productDescriptions)
                .append(consumerInformation, product.consumerInformation)
                .append(productRestrictions, product.productRestrictions)
                .append(size, product.size)
                .append(legacySize, product.legacySize)
                .append(colours, product.colours)
                .append(season, product.season)
                .append(productLife, product.productLife)
                .append(baseTradeItemFormat, product.baseTradeItemFormat)
                .append(demandPlanning, product.demandPlanning)
                .append(version, product.version)
                .append(groups, product.groups)
                .append(tax, product.tax)
                .append(strokeDesc, product.strokeDesc)
                .append(storeDisplaySales, product.storeDisplaySales)
                .append(freshChilled, product.freshChilled)
                .append(suspendedDate, product.suspendedDate)
                .append(suppliers, product.suppliers)
                .append(pack, product.pack)
                .append(properties, product.properties)
                .append(hierarchies, product.hierarchies)
                .append(boms, product.boms)
                .append(productHierarchies, product.productHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(parentProductId)
                .append(legacyProductId)
                .append(productType)
                .append(merchandiseCat)
                .append(productCategory)
                .append(lastUpdatedSource)
                .append(barcodes)
                .append(status)
                .append(brandId)
                .append(brandDesc)
                .append(assortmentListType)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourCode)
                .append(barcodeIndicator)
                .append(colourDesc)
                .append(customs)
                .append(productDescriptions)
                .append(consumerInformation)
                .append(productRestrictions)
                .append(size)
                .append(legacySize)
                .append(colours)
                .append(season)
                .append(ecomExclusive)
                .append(productLife)
                .append(baseTradeItemFormat)
                .append(demandPlanning)
                .append(version)
                .append(groups)
                .append(tax)
                .append(strokeDesc)
                .append(storeDisplaySales)
                .append(freshChilled)
                .append(suspendedDate)
                .append(suppliers)
                .append(pack)
                .append(properties)
                .append(hierarchies)
                .append(boms)
                .append(productHierarchies)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("parentProductId", parentProductId)
                .append("legacyProductId", legacyProductId)
                .append("productType", productType)
                .append("merchandiseCat", merchandiseCat)
                .append("productCategory", productCategory)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("barcodes", barcodes)
                .append("status", status)
                .append("brandId", brandId)
                .append("brandDesc", brandDesc)
                .append("assortmentListType", assortmentListType)
                .append("strokeNumber", strokeNumber)
                .append("hierarchyLevel8", hierarchyLevel8)
                .append("colourCode", colourCode)
                .append("barcodeIndicator", barcodeIndicator)
                .append("colourDesc", colourDesc)
                .append("customs", customs)
                .append("productDescriptions", productDescriptions)
                .append("consumerInformation", consumerInformation)
                .append("productRestrictions", productRestrictions)
                .append("size", size)
                .append("legacySize", legacySize)
                .append("colours", colours)
                .append("season", season)
                .append("ecomExclusive", ecomExclusive)
                .append("productLife", productLife)
                .append("baseTradeItemFormat", baseTradeItemFormat)
                .append("demandPlanning", demandPlanning)
                .append("version", version)
                .append("groups", groups)
                .append("tax", tax)
                .append("strokeDesc", strokeDesc)
                .append("storeDisplaySales", storeDisplaySales)
                .append("freshChilled", freshChilled)
                .append("suspendedDate", suspendedDate)
                .append("suppliers", suppliers)
                .append("pack", pack)
                .append("properties", properties)
                .append("hierarchies", hierarchies)
                .append("boms", boms)
                .append("productHierarchies", productHierarchies)
                .toString();
    }

    public Boolean isEcomExclusive() {
        return ecomExclusive;
    }

    public void setEcomExclusive(final Boolean ecomExclusive) {
        this.ecomExclusive = ecomExclusive;
    }

    public List<Supplier> getSuppliers() {
        return suppliers;
    }

    public void setSuppliers(final List<Supplier> suppliers) {
        this.suppliers = suppliers;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class DemandPlanning {

        private String country;

        @JsonProperty(value = "status")
        @Field(value = "demandPlanningStatus")
        private ProductEnums.Status status;

        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activationDate;

        private String salesProfile;

        private String salesProfileDesc;

        @JsonProperty
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activeForOrderingStart;

        @JsonProperty
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activeForOrderingEnd;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public ProductEnums.Status getStatus() {
            return status;
        }

        public void setStatus(ProductEnums.Status status) {
            this.status = status;
        }

        public LocalDate getActivationDate() {
            return activationDate;
        }

        public void setActivationDate(LocalDate activationDate) {
            this.activationDate = activationDate;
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

        public LocalDate getActiveForOrderingStart() {
            return activeForOrderingStart;
        }

        public void setActiveForOrderingStart(final LocalDate activeForOrderingStart) {
            this.activeForOrderingStart = activeForOrderingStart;
        }

        public LocalDate getActiveForOrderingEnd() {
            return activeForOrderingEnd;
        }

        public void setActiveForOrderingEnd(final LocalDate activeForOrderingEnd) {
            this.activeForOrderingEnd = activeForOrderingEnd;
        }

        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            final DemandPlanning that = (DemandPlanning) object;

            return new EqualsBuilder()
                    .append(country, that.country)
                    .append(status, that.status)
                    .append(activationDate, that.activationDate)
                    .append(salesProfile, that.salesProfile)
                    .append(salesProfileDesc, that.salesProfileDesc)
                    .append(activeForOrderingStart, that.activeForOrderingStart)
                    .append(activeForOrderingEnd, that.activeForOrderingEnd)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(country)
                    .append(status)
                    .append(activationDate)
                    .append(salesProfile)
                    .append(salesProfileDesc)
                    .append(activeForOrderingStart)
                    .append(activeForOrderingEnd)
                    .toHashCode();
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

    public static class Barcodes {

        /**
         * The UPC is set with only 8 digits.
         */
        @JsonProperty(value = "UPC")
        @Field(value = "UPC")
        private String upc;

        /**
         * The EAN13 is set with only 13 digits.
         */
        @JsonProperty(value = "EAN13")
        @Field(value = "EAN13")
        private String ean13;

        @JsonProperty(value = "EAN8")
        @Field(value = "EAN8")
        private String ean8;

        @JsonProperty(value = "SHORTCODE")
        @Field(value = "SHORTCODE")
        private String shortCode;

        @JsonProperty(value = "UPCA")
        @Field(value = "UPCA")
        private String upcA;

        public String getUpc() {
            return upc;
        }

        public void setUpc(final String upc) {
            this.upc = upc;
        }

        public String getEan8() {
            return ean8;
        }

        public void setEan8(final String ean8) {
            this.ean8 = ean8;
        }

        public String getEan13() {
            return ean13;
        }

        public void setEan13(final String ean13) {
            this.ean13 = ean13;
        }

        public String getShortCode() {
            return shortCode;
        }

        public void setShortCode(final String shortCode) {
            this.shortCode = shortCode;
        }

        public String getUpcA() {
            return upcA;
        }

        public void setUpcA(String upcA) {
            this.upcA = upcA;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("upc", upc)
                    .append("ean13", ean13)
                    .append("ean8", ean8)
                    .append("shortCode", shortCode)
                    .append("upcA", upcA)
                    .toString();
        }

        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            final Barcodes barcode = (Barcodes) object;

            return new EqualsBuilder()
                    .append(upc, barcode.upc)
                    .append(ean8, barcode.ean8)
                    .append(ean13, barcode.ean13)
                    .append(shortCode, barcode.shortCode)
                    .append(upcA, barcode.upcA)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(upc)
                    .append(ean8)
                    .append(ean13)
                    .append(shortCode)
                    .append(upcA)
                    .toHashCode();
        }
    }

    public static class Size {


        @JsonProperty(value = "primarySizeDesc")
        @Field(value = "primarySizeDesc")
        private String primarySizeDesc;

        @JsonProperty(value = "primarySizePosition")
        @Field(value = "primarySizePosition")
        private Integer primarySizePosition;

        @JsonProperty(value = "secondarySizeDesc")
        @Field(value = "secondarySizeDesc")
        private String secondarySizeDesc;

        @JsonProperty(value = "secondarySizePosition")
        @Field(value = "secondarySizePosition")
        private Integer secondarySizePosition;

        public String getPrimarySizeDesc() {
            return primarySizeDesc;
        }

        public void setPrimarySizeDesc(final String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        public Integer getPrimarySizePosition() {
            return primarySizePosition;
        }

        public void setPrimarySizePosition(final Integer primarySizePosition) {
            this.primarySizePosition = primarySizePosition;
        }

        public String getSecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setSecondarySizeDesc(final String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        public Integer getSecondarySizePosition() {
            return secondarySizePosition;
        }

        public void setSecondarySizePosition(Integer secondarySizePosition) {
            this.secondarySizePosition = secondarySizePosition;
        }

        @Override
        public String toString() {
            return "{ primarySizeDesc='" + primarySizeDesc + '\''
                    + ", primarySizePosition='" + primarySizePosition + '\''
                    + ", secondarySizeDesc='" + secondarySizeDesc + '\''
                    + ", secondarySizePosition='" + secondarySizePosition + '\''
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

            final Size size = (Size) object;

            return new EqualsBuilder()
                    .append(primarySizeDesc, size.primarySizeDesc)
                    .append(primarySizePosition, size.primarySizePosition)
                    .append(secondarySizeDesc, size.secondarySizeDesc)
                    .append(secondarySizePosition, size.secondarySizePosition)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(primarySizeDesc)
                    .append(primarySizePosition)
                    .append(secondarySizeDesc)
                    .append(secondarySizePosition)
                    .toHashCode();
        }
    }

    public static class Description {

        private ProductEnums.TextDescType textDescType;

        private String textDesc;

        public String getTextLanguage() {
            return textLanguage;
        }

        public void setTextLanguage(final String textLanguage) {
            this.textLanguage = textLanguage;
        }

        private String textLanguage;

        public ProductEnums.TextDescType getTextDescType() {
            return textDescType;
        }

        public void setTextDescType(final ProductEnums.TextDescType textDescType) {
            this.textDescType = textDescType;
        }

        public String getTextDesc() {
            return textDesc;
        }

        public void setTextDesc(final String textDesc) {
            this.textDesc = textDesc;
        }

        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            final Description description = (Description) object;

            return new EqualsBuilder()
                    .append(textDescType, description.textDescType)
                    .append(textDesc, description.textDesc)
                    .append(textLanguage, description.textLanguage)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(textDescType)
                    .append(textDesc)
                    .append(textLanguage)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "Description{"
                    + "textDescType='" + textDescType + '\''
                    + ", textDesc='" + textDesc + '\''
                    + ", textLanguage='" + textLanguage + '\''
                    + '}';
        }
    }

    public static class ProductLife {

        private ProductEnums.PeriodIndicatorEnum periodIndicator;

        private String totalShelfLife;

        public ProductEnums.PeriodIndicatorEnum getPeriodIndicator() {
            return periodIndicator;
        }

        public void setPeriodIndicator(final ProductEnums.PeriodIndicatorEnum periodIndicator) {
            this.periodIndicator = periodIndicator;
        }

        public String getTotalShelfLife() {
            return totalShelfLife;
        }

        public void setTotalShelfLife(final String totalShelfLife) {
            this.totalShelfLife = totalShelfLife;
        }

        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            final ProductLife that = (ProductLife) object;

            return new EqualsBuilder()
                    .append(periodIndicator, that.periodIndicator)
                    .append(totalShelfLife, that.totalShelfLife)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(periodIndicator)
                    .append(totalShelfLife)
                    .toHashCode();
        }

        @Override
        public String toString() {
            final StringBuffer sb = new StringBuffer("ProductLife{");
            sb.append("periodIndicator=").append(periodIndicator);
            sb.append(", totalShelfLife='").append(totalShelfLife).append('\'');
            sb.append('}');
            return sb.toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ConsumerInformation {

        @JsonProperty
        private Double alcoholPercentage;

        @JsonProperty
        private Double numberOfServings;

        public Double getAlcoholPercentage() {
            return alcoholPercentage;
        }

        public void setAlcoholPercentage(final Double alcoholPercentage) {
            this.alcoholPercentage = alcoholPercentage;
        }

        public Double getNumberOfServings() {
            return numberOfServings;
        }

        public void setNumberOfServings(Double numberOfServings) {
            this.numberOfServings = numberOfServings;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("alcoholPercentage", alcoholPercentage)
                    .append("numberOfServings", numberOfServings)
                    .toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            ConsumerInformation that = (ConsumerInformation) object;

            return new EqualsBuilder()
                    .append(alcoholPercentage, that.alcoholPercentage)
                    .append(numberOfServings, that.numberOfServings)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(alcoholPercentage)
                    .append(numberOfServings)
                    .toHashCode();
        }
    }

    public static class Pack {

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
}