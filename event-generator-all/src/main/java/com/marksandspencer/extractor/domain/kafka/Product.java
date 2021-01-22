package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.Barcodes;
import com.marksandspencer.extractor.domain.BillOfMaterial;
import com.marksandspencer.extractor.domain.Colour;
import com.marksandspencer.extractor.domain.ConsumerInformation;
import com.marksandspencer.extractor.domain.Customs;
import com.marksandspencer.extractor.domain.DeliveryData;
import com.marksandspencer.extractor.domain.DemandPlanning;
import com.marksandspencer.extractor.domain.Description;
import com.marksandspencer.extractor.domain.FreshChilled;
import com.marksandspencer.extractor.domain.Hierarchies;
import com.marksandspencer.extractor.domain.LegacySize;
import com.marksandspencer.extractor.domain.Pack;
import com.marksandspencer.extractor.domain.ProductGroups;
import com.marksandspencer.extractor.domain.ProductHierarchy;
import com.marksandspencer.extractor.domain.ProductLife;
import com.marksandspencer.extractor.domain.ProductProperties;
import com.marksandspencer.extractor.domain.ProductRestrictions;
import com.marksandspencer.extractor.domain.ProductSeason;
import com.marksandspencer.extractor.domain.Size;
import com.marksandspencer.extractor.domain.StoreDisplaySales;
import com.marksandspencer.extractor.domain.StrokeDescription;
import com.marksandspencer.extractor.domain.Supplier;
import com.marksandspencer.extractor.domain.Tax;
import com.marksandspencer.extractor.domain.Version;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import com.marksandspencer.extractor.domain.enums.ProductEnums;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

// This annotation says to save these variables only if the are not empty
// This means not empty string and not null
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder( {
        "productId",
        "messageId",
        "sourceTransactionId",
        "offset",
        "partition",
        "lastUpdated",
        "lastUpdatedSource",
        "createdOn",
        "productCategory",
        "parentProductId",
        "legacyProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "assortmentListType",
        "productType",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "outletProduct",
        "customs",
        "productDescriptions",
        "size",
        "legacySize",
        "colours",
        "isEcomExclusive",
        "season",
        "baseTradeItemFormat",
        "demandPlanning",
        "version",
        "tax",
        "groups",
        "strokeDesc",
        "storeDisplaySales",
        "hierarchies",
        "freshChilled",
        "suspendedDate",
        "suppliers",
        "deliveryData",
        "productHierarchies",
        "hazardousMaterialNumber",
        "hazardousMaterialDescription"
        })

public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    private String _id;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String sourceTransactionId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private String partition;

    //todo
    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate createdOn;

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
    private Boolean barcodeIndicator;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourDesc;

    @JsonProperty
    private String colourCode;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate suspendedDate;

    /**
     * Will set the default as 'N', aka products are not outlet unless they have any value in this SAP field.
     */
    @JsonProperty
    private String outletProduct;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Customs customs;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Description> productDescriptions;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ConsumerInformation consumerInformation;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductRestrictions productRestrictions;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Size size;

    @JsonProperty
    private LegacySize legacySize;

    private List<Colour> colours;

    @JsonProperty
    private Boolean isEcomExclusive;

    @JsonProperty
    @JsonDeserialize(as = ProductSeason.class)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductSeason season;

    @JsonProperty
    private ProductEnums.BaseTradeItemFormat baseTradeItemFormat;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Version> version;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<DemandPlanning> demandPlanning;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductLife productLife;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_DEFAULT, content = JsonInclude.Include.NON_DEFAULT)
    private ProductGroups groups;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Tax> tax;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<StrokeDescription> strokeDesc;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private StoreDisplaySales storeDisplaySales;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private FreshChilled freshChilled;

    @JsonProperty
    private List<Supplier> suppliers;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Pack> pack;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductProperties properties;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private DeliveryData deliveryData;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<BillOfMaterial> boms;

    @JsonProperty
    private Hierarchies hierarchies;

    public DeliveryData getDeliveryData() {
        return deliveryData;
    }

    public void setDeliveryData(DeliveryData deliveryData) {
        this.deliveryData = deliveryData;
    }

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ProductHierarchy> productHierarchies;

    public List<Pack> getPack() {
        return pack;
    }

    public void setPack(List<Pack> pack) {
        this.pack = pack;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(final String _id) {
        this._id = _id;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(final LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public String getPartition() {
        return partition;
    }

    public void setPartition(String partition) {
        this.partition = partition;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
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

    public String getOutletProduct() {
        return outletProduct;
    }

    public void setOutletProduct(final String outletProduct) {
        this.outletProduct = outletProduct;
    }

    public Customs getCustoms() {
        return customs;
    }

    public void setCustoms(final Customs customs) {
        this.customs = customs;
    }

    public List<Description> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<Description> productDescriptions) {
        this.productDescriptions = productDescriptions;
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

    public Boolean isEcomExclusive() {
        return isEcomExclusive;
    }

    public void setEcomExclusive(final Boolean isEcomExclusive) {
        this.isEcomExclusive = isEcomExclusive;
    }

    public Boolean isBarcodeIndicator() {
        return barcodeIndicator;
    }

    public void setBarcodeIndicator(final Boolean barcodeIndicator) {
        this.barcodeIndicator = barcodeIndicator;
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

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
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

    public ProductSeason getSeason() {
        return season;
    }

    public void setSeason(final ProductSeason season) {
        this.season = season;
    }

    public ProductEnums.BaseTradeItemFormat getBaseTradeItemFormat() {
        return baseTradeItemFormat;
    }

    public void setBaseTradeItemFormat(final ProductEnums.BaseTradeItemFormat baseTradeItemFormat) {
        this.baseTradeItemFormat = baseTradeItemFormat;
    }

    public List<Colour> getColours() {
        return colours;
    }

    public void setColours(List<Colour> colours) {
        this.colours = colours;
    }

    public LegacySize getLegacySize() {
        return legacySize;
    }

    public void setLegacySize(LegacySize legacySize) {
        this.legacySize = legacySize;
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

    public Hierarchies getHierarchies() {
        return hierarchies;
    }

    public void setHierarchies(Hierarchies hierarchies) {
        this.hierarchies = hierarchies;
    }

    public List<ProductHierarchy> getProductHierarchies() {
        return productHierarchies;
    }

    public void setProductHierarchies(List<ProductHierarchy> productHierarchies) {
        this.productHierarchies = productHierarchies;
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


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Product product = (Product) o;

        return new EqualsBuilder()
                .append(barcodeIndicator, product.barcodeIndicator)
                .append(isEcomExclusive, product.isEcomExclusive)
                .append(_id, product._id)
                .append(messageId, product.messageId)
                .append(sourceTransactionId, product.sourceTransactionId)
                .append(offset, product.offset)
                .append(partition, product.partition)
                .append(lastUpdatedSource, product.lastUpdatedSource)
                .append(createdOn, product.createdOn)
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
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourDesc, product.colourDesc)
                .append(colourCode, product.colourCode)
                .append(suspendedDate, product.suspendedDate)
                .append(outletProduct, product.outletProduct)
                .append(customs, product.customs)
                .append(productDescriptions, product.productDescriptions)
                .append(consumerInformation, product.consumerInformation)
                .append(productRestrictions, product.productRestrictions)
                .append(size, product.size)
                .append(legacySize, product.legacySize)
                .append(colours, product.colours)
                .append(season, product.season)
                .append(baseTradeItemFormat, product.baseTradeItemFormat)
                .append(version, product.version)
                .append(demandPlanning, product.demandPlanning)
                .append(productLife, product.productLife)
                .append(groups, product.groups)
                .append(tax, product.tax)
                .append(strokeDesc, product.strokeDesc)
                .append(storeDisplaySales, product.storeDisplaySales)
                .append(freshChilled, product.freshChilled)
                .append(suppliers, product.suppliers)
                .append(pack, product.pack)
                .append(properties, product.properties)
                .append(hierarchies, product.hierarchies)
                .append(boms, product.boms)
                .append(deliveryData, product.deliveryData)
                .append(productHierarchies, product.productHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(_id)
                .append(messageId)
                .append(sourceTransactionId)
                .append(offset)
                .append(partition)
                .append(lastUpdatedSource)
                .append(createdOn)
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
                .append(barcodeIndicator)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourDesc)
                .append(colourCode)
                .append(suspendedDate)
                .append(outletProduct)
                .append(customs)
                .append(productDescriptions)
                .append(consumerInformation)
                .append(productRestrictions)
                .append(size)
                .append(legacySize)
                .append(colours)
                .append(isEcomExclusive)
                .append(season)
                .append(baseTradeItemFormat)
                .append(version)
                .append(demandPlanning)
                .append(productLife)
                .append(groups)
                .append(tax)
                .append(strokeDesc)
                .append(storeDisplaySales)
                .append(freshChilled)
                .append(suppliers)
                .append(pack)
                .append(properties)
                .append(hierarchies)
                .append(boms)
                .append(deliveryData)
                .append(productHierarchies)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", _id)
                .append("messageId", messageId)
                .append("sourceTransactionId", sourceTransactionId)
                .append("offset", offset)
                .append("partition", partition)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("createdOn", createdOn)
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
                .append("barcodeIndicator", barcodeIndicator)
                .append("strokeNumber", strokeNumber)
                .append("hierarchyLevel8", hierarchyLevel8)
                .append("colourDesc", colourDesc)
                .append("colourCode", colourCode)
                .append("suspendedDate", suspendedDate)
                .append("outletProduct", outletProduct)
                .append("customs", customs)
                .append("productDescriptions", productDescriptions)
                .append("consumerInformation", consumerInformation)
                .append("productRestrictions", productRestrictions)
                .append("size", size)
                .append("isEcomExclusive", isEcomExclusive)
                .append("season", season)
                .append("baseTradeItemFormat", baseTradeItemFormat)
                .append("version", version)
                .append("demandPlanning", demandPlanning)
                .append("productLife", productLife)
                .append("groups", groups)
                .append("tax", tax)
                .append("strokeDesc", strokeDesc)
                .append("storeDisplaySales", storeDisplaySales)
                .append("colours", colours)
                .append("legacySize", legacySize)
                .append("freshChilled", freshChilled)
                .append("suppliers", suppliers)
                .append("properties", properties)
                .append("hierarchies", hierarchies)
                .append("boms", boms)
                .append("deliveryData", deliveryData)
                .append("productHierarchies", productHierarchies)
                .toString();
    }


}
