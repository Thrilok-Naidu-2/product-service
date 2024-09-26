package com.marksandspencer.eventgenerator.domain.event;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.eventgenerator.domain.Barcodes;
import com.marksandspencer.eventgenerator.domain.Colour;
import com.marksandspencer.eventgenerator.domain.ConsumerInformation;
import com.marksandspencer.eventgenerator.domain.Customs;
import com.marksandspencer.eventgenerator.domain.DeliveryData;
import com.marksandspencer.eventgenerator.domain.DemandPlanning;
import com.marksandspencer.eventgenerator.domain.Description;
import com.marksandspencer.eventgenerator.domain.FreshChilled;
import com.marksandspencer.eventgenerator.domain.Hierarchies;
import com.marksandspencer.eventgenerator.domain.LegacySize;
import com.marksandspencer.eventgenerator.domain.Pack;
import com.marksandspencer.eventgenerator.domain.ProductGroups;
import com.marksandspencer.eventgenerator.domain.ProductHierarchy;
import com.marksandspencer.eventgenerator.domain.ProductLife;
import com.marksandspencer.eventgenerator.domain.ProductProperties;
import com.marksandspencer.eventgenerator.domain.ProductRestrictions;
import com.marksandspencer.eventgenerator.domain.ProductSeason;
import com.marksandspencer.eventgenerator.domain.Size;
import com.marksandspencer.eventgenerator.domain.StoreDisplaySales;
import com.marksandspencer.eventgenerator.domain.StrokeDescription;
import com.marksandspencer.eventgenerator.domain.Supplier;
import com.marksandspencer.eventgenerator.domain.Tax;
import com.marksandspencer.eventgenerator.domain.Version;
import com.marksandspencer.eventgenerator.domain.enums.ProductEnums;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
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
    private String priceBandCategoryDesc;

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
    private ProductSeason season;

    @JsonProperty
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
    private DeliveryData deliveryData;


    @JsonProperty
    private Hierarchies hierarchies;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ProductHierarchy> productHierarchies;

    @JsonIgnore
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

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

    public String getPriceBandCategoryDesc() {
        return priceBandCategoryDesc;
    }

    public void setPriceBandCategoryDesc(final String priceBandCategoryDesc) {
        this.priceBandCategoryDesc = priceBandCategoryDesc;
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

    public ProductSeason getSeason() {
        return season;
    }

    public void setSeason(final ProductSeason season) {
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

    public DeliveryData getDeliveryData() {
        return deliveryData;
    }

    public void setDeliveryData(DeliveryData deliveryData) {
        this.deliveryData = deliveryData;
    }

    public List<StrokeDescription> getStrokeDesc() {
        return strokeDesc;
    }

    public void setStrokeDesc(final List<StrokeDescription> strokeDesc) {
        this.strokeDesc = strokeDesc;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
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
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(brandId, product.brandId)
                .append(brandDesc, product.brandDesc)
                .append(assortmentListType, product.assortmentListType)
                .append(priceBandCategoryDesc, product.priceBandCategoryDesc)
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
                .append(deliveryData, product.deliveryData)
                .append(hierarchies, product.hierarchies)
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
                .append(barcodes)
                .append(status)
                .append(brandId)
                .append(brandDesc)
                .append(assortmentListType)
                .append(priceBandCategoryDesc)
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
                .append(deliveryData)
                .append(hierarchies)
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
                .append("barcodes", barcodes)
                .append("status", status)
                .append("brandId", brandId)
                .append("brandDesc", brandDesc)
                .append("assortmentListType", assortmentListType)
                .append("priceBandCategoryDesc", priceBandCategoryDesc)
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
                .append("deliveryData", deliveryData)
                .append("hierarchies", hierarchies)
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

    public List<ProductHierarchy> getProductHierarchies() {
        return productHierarchies;
    }

    public void setProductHierarchies(List<ProductHierarchy> productHierarchies) {
        this.productHierarchies = productHierarchies;
    }


}