package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.product.domain.ProductEnums.ProductType;
import com.marksandspencer.product.enums.PriceBandCategory;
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

/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "productDescriptions",
        "baseTradeItemFormat",
        "productCategory",
        "parentProductId",
        "legacyProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "brandId",
        "brandDesc",
        "assortmentListType",
        "priceBandCategory",
        "productType",
        "lastUpdatedSource",
        "strokeNumber",
        "barcodeIndicator",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "consumerInformation",
        "size",
        "legacySize",
        "colours",
        "ecomExclusive",
        "season",
        "productLife",
        "demandPlanning",
        "version",
        "tax",
        "groups",
        "strokeDesc",
        "storeDisplaySales",
        "productRestrictions",
        "freshChilled",
        "suspendedDate",
        "customs",
        "suppliers",
        "properties",
        "hierarchies"
        })

/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    private String parentProductId;

    @JsonProperty
    private String legacyProductId;

    @JsonProperty
    private ProductType productType;

    @JsonProperty
    private String merchandiseCat;

    @JsonProperty
    private ProductEnums.ProductCategory productCategory;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty(value = "productDescriptions")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    // required field
    private List<ProductDescription> productDescriptions;

    @JsonProperty
    private ProductEnums.BaseTradeItemFormat baseTradeItemFormat;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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
    private PriceBandCategory priceBandCategory;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourCode;

    @JsonProperty
    private String colourDesc;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ConsumerInformation consumerInformation;

    @JsonProperty
    private Boolean barcodeIndicator;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Size size;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private LegacySize legacySize;

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Colour> colours;

    @JsonProperty
    private Boolean ecomExclusive;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Season season;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductLife productLife;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<DemandPlanning> demandPlanning;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Version> version;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductGroups groups;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Tax> tax;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<StrokeDescription> strokeDesc;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private StoreDisplaySales storeDisplaySales;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductRestrictions productRestrictions;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private FreshChilled freshChilled;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate suspendedDate;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Customs customs;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Supplier> suppliers;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Pack> pack;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductProperties properties;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Hierarchies hierarchies;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<BillOfMaterial> boms;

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

    public ProductType getProductType() {
        return productType;
    }

    public void setProductType(final ProductType productType) {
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

    public List<ProductDescription> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<ProductDescription> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public List<Product.DemandPlanning> getDemandPlanning() {
        return demandPlanning;
    }

    public void setDemandPlanning(List<Product.DemandPlanning> demandPlanning) {
        this.demandPlanning = demandPlanning;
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

    public ConsumerInformation getConsumerInformation() {
        return consumerInformation;
    }

    public void setConsumerInformation(final ConsumerInformation consumerInformation) {
        this.consumerInformation = consumerInformation;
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

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(final String brandId) {
        this.brandId = brandId;
    }

    public String getBrandDesc() {
        return brandDesc;
    }

    public void setBrandDesc(final String brandDesc) {
        this.brandDesc = brandDesc;
    }

    public ProductEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final ProductEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public PriceBandCategory getPriceBandCategory() {
        return priceBandCategory;
    }

    public void setPriceBandCategory(final PriceBandCategory priceBandCategory) {
        this.priceBandCategory = priceBandCategory;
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

    public ProductEnums.BaseTradeItemFormat getBaseTradeItemFormat() {
        return baseTradeItemFormat;
    }

    public void setBaseTradeItemFormat(final ProductEnums.BaseTradeItemFormat baseTradeItemFormat) {
        this.baseTradeItemFormat = baseTradeItemFormat;
    }

    public Boolean isEcomExclusive() {
        return ecomExclusive;
    }

    public void setEcomExclusive(final Boolean ecomExclusive) {
        this.ecomExclusive = ecomExclusive;
    }

    public ProductLife getProductLife() {
        return productLife;
    }

    public void setProductLife(final ProductLife productLife) {
        this.productLife = productLife;
    }

    public List<StrokeDescription> getStrokeDesc() {
        return strokeDesc;
    }

    public void setStrokeDesc(List<StrokeDescription> strokeDesc) {
        this.strokeDesc = strokeDesc;
    }

    public StoreDisplaySales getStoreDisplaySales() {
        return storeDisplaySales;
    }

    public void setStoreDisplaySales(StoreDisplaySales storeDisplaySales) {
        this.storeDisplaySales = storeDisplaySales;
    }

    public ProductRestrictions getProductRestrictions() {
        return productRestrictions;
    }

    public void setProductRestrictions(ProductRestrictions productRestrictions) {
        this.productRestrictions = productRestrictions;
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

    public Customs getCustoms() {
        return customs;
    }

    public void setCustoms(final Customs customs) {
        this.customs = customs;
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

    public List<Supplier> getSuppliers() {
        return suppliers;
    }

    public void setSuppliers(final List<Supplier> suppliers) {
        this.suppliers = suppliers;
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

    @JsonIgnore
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private DeliveryData deliveryData;

    public DeliveryData getDeliveryData() {
        return deliveryData;
    }

    public void setDeliveryData(DeliveryData deliveryData) {
        this.deliveryData = deliveryData;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Product product = (Product) o;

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
                .append(productDescriptions, product.productDescriptions)
                .append(baseTradeItemFormat, product.baseTradeItemFormat)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(brandId, product.brandId)
                .append(brandDesc, product.brandDesc)
                .append(assortmentListType, product.assortmentListType)
                .append(priceBandCategory, product.priceBandCategory)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .append(colourDesc, product.colourDesc)
                .append(consumerInformation, product.consumerInformation)
                .append(size, product.size)
                .append(legacySize, product.legacySize)
                .append(colours, product.colours)
                .append(season, product.season)
                .append(productLife, product.productLife)
                .append(priceBandCategory, product.priceBandCategory)
                .append(demandPlanning, product.demandPlanning)
                .append(version, product.version)
                .append(groups, product.groups)
                .append(tax, product.tax)
                .append(strokeDesc, product.strokeDesc)
                .append(storeDisplaySales, product.storeDisplaySales)
                .append(productRestrictions, product.productRestrictions)
                .append(freshChilled, product.freshChilled)
                .append(suspendedDate, product.suspendedDate)
                .append(customs, product.customs)
                .append(suppliers, product.suppliers)
                .append(pack, product.pack)
                .append(properties, product.properties)
                .append(hierarchies, product.hierarchies)
                .append(boms, product.boms)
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
                .append(productDescriptions)
                .append(baseTradeItemFormat)
                .append(barcodes)
                .append(status)
                .append(brandId)
                .append(brandDesc)
                .append(assortmentListType)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourCode)
                .append(colourDesc)
                .append(consumerInformation)
                .append(barcodeIndicator)
                .append(size)
                .append(legacySize)
                .append(colours)
                .append(ecomExclusive)
                .append(season)
                .append(productLife)
                .append(priceBandCategory)
                .append(demandPlanning)
                .append(version)
                .append(groups)
                .append(tax)
                .append(strokeDesc)
                .append(storeDisplaySales)
                .append(productRestrictions)
                .append(freshChilled)
                .append(suspendedDate)
                .append(customs)
                .append(suppliers)
                .append(pack)
                .append(properties)
                .append(hierarchies)
                .append(boms)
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
                .append("productDescriptions", productDescriptions)
                .append("baseTradeItemFormat", baseTradeItemFormat)
                .append("barcodes", barcodes)
                .append("status", status)
                .append("brandId", brandId)
                .append("brandDesc", brandDesc)
                .append("assortmentListType", assortmentListType)
                .append("priceBandCat", priceBandCategory)
                .append("strokeNumber", strokeNumber)
                .append("hierarchyLevel8", hierarchyLevel8)
                .append("colourCode", colourCode)
                .append("colourDesc", colourDesc)
                .append("consumerInformation", consumerInformation)
                .append("barcodeIndicator", barcodeIndicator)
                .append("size", size)
                .append("legacySize", legacySize)
                .append("colours", colours)
                .append("ecomExclusive", ecomExclusive)
                .append("season", season)
                .append("productLife", productLife)
                .append("priceBandCat", priceBandCategory)
                .append("demandPlanning", demandPlanning)
                .append("version", version)
                .append("groups", groups)
                .append("tax", tax)
                .append("strokeDesc", strokeDesc)
                .append("storeDisplaySales", storeDisplaySales)
                .append("productRestrictions", productRestrictions)
                .append("freshChilled", freshChilled)
                .append("suspendedDate", suspendedDate)
                .append("customs", customs)
                .append("suppliers", suppliers)
                .append("pack", pack)
                .append("properties", properties)
                .append("hierarchies", hierarchies)
                .append("boms", boms)
                .toString();
    }

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class DemandPlanning {

        @JsonProperty
        private String country;

        @JsonProperty(value = "status")
        @Field(value = "demandPlanningStatus")
        private ProductEnums.Status demandPlanningStatus;

        @JsonProperty
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activationDate;

        @JsonProperty
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activeForOrderingStart;

        @JsonProperty
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activeForOrderingEnd;

        @JsonProperty
        private String salesProfile;

        @JsonProperty
        private String salesProfileDesc;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public ProductEnums.Status getStatus() {
            return demandPlanningStatus;
        }

        public void setStatus(ProductEnums.Status demandPlanningStatus) {
            this.demandPlanningStatus = demandPlanningStatus;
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
        public String toString() {
            return "DemandPlanning{"
                    + "country='" + country + '\''
                    + ", status=" + demandPlanningStatus
                    + ", activationDate=" + activationDate
                    + ", salesProfile='" + salesProfile + '\''
                    + ", salesProfileDesc='" + salesProfileDesc + '\''
                    + ", activeForOrderingStart='" + activeForOrderingStart + '\''
                    + ", activeForOrderingEnd=" + activeForOrderingEnd + '\''
                    + '}';
        }
    }

    /**
     * This class is a specific map in the database and these fields are an enum in the extractor.
     * However to respond in the correct XML format was not working.
     */
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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
            return "{primarySizeDesc='" + primarySizeDesc + '\''
                    + ", primarySizePosition='" + primarySizePosition + '\''
                    + ", secondarySizeDesc='" + secondarySizeDesc + '\''
                    + ", secondarySizePosition='" + secondarySizePosition + '\''
                    + '}';
        }

    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class ProductLife {

        @JsonProperty
        private String totalShelfLife;

        @JsonProperty
        private ProductEnums.PeriodIndicatorEnum periodIndicator;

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
        public boolean equals(final Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            final ProductLife that = (ProductLife) o;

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
            sb.append("totalShelfLife='").append(totalShelfLife).append('\'');
            sb.append(", periodIndicator=").append(periodIndicator);
            sb.append('}');
            return sb.toString();
        }
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            ConsumerInformation that = (ConsumerInformation) o;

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

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class Pack {

        @JsonProperty
        private String packID;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

            Pack pack = (Pack) o;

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
