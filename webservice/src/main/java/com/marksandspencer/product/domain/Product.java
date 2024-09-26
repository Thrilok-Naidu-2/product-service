package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.product.domain.ProductEnums.ProductType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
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
        "priceBandCategoryDesc",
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
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. In MnS a product ID can only have have one TradeItemFormat (i.e. EA, KG, L) Mapping I0016/ArticleHeader/Article/ArticleNo")
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @Schema(description = "ProductID of generic. Expect to be the same as ProductID in case of single and generic Articles. Mapping I0016/ArticleHeader/ParentArticle")
    private String parentProductId;

    @JsonProperty
    @Schema(description = "This is the legacy UPC id used as the unique key for the product in legacy application. Mapping I0016/Article/UOM/MainIntlArticleNo, where UOM.UoM = Article.BaseUoM")
    private String legacyProductId;

    @JsonProperty
    @Schema(description = "This defines whether the article is perishable etc. Mapping I0016/ArticleHeader/ArticleType and code to description mapping")
    private ProductType productType;

    @JsonProperty
    @Schema(description = "Defines the Merchandise category link. Mapping I0016/ArticleHeader/MerchandiseCat - just ue code for now")
    private String merchandiseCat;

    @JsonProperty
    @Schema(description = "This defines whether the Article is a variant, generic, single or SalesSet eg.BOM. Mapping I0016/ArticleHeader/Article/ArticleCategory and code to desc mapping (00 is SingleArticle, 02 is VariantArticle, 10 is SalesSet - for info 01 is GenericArticle)")
    private ProductEnums.ProductCategory productCategory;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @Schema(description = "Mapping I0016/Header/CreatedTimestamp. Date & time in UTC time zone and in ISO 8601 format. Example: 2017-08-31T10:11:12.345Z")
    private Instant lastUpdatedSource;

    @JsonProperty(value = "productDescriptions")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    // required field
    @Schema(description = "Defines the description in terms of description types and language. LONG description is from segment I0016/ArticleHeader/Article/ArticleDescription; TILL is from I0016/ArticleHeader/Article/UoM/UoMArtText where TextT ID = 02 ")
    private List<ProductDescription> productDescriptions;

    @JsonProperty
    @Schema(description = "Only L, EA or KGM allowed. Defines the base units of the product. Mapping I0016/ArticleHeader/Article/BaseUoM")
    private ProductEnums.BaseTradeItemFormat baseTradeItemFormat;

    @JsonProperty
    @Schema(description = "A product may have multiple barcodes. The length of the barcode is determined by the barcode category. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNo where UOM.UoM = Article.BaseUoM.")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Barcodes barcodes;

    @JsonProperty
    @Schema(description = "Defines the state in the lifecycle of a product. This is also used to identify if the product can be bought and can be date driven. Mapping I0016/ArticleHeader/Article/CreationStatus")
    private String status;

    @JsonProperty
    @Schema(description = "Brand Id related to the product where 201 is M&S Foods Brand , 202 - Foods Branded goods. Mapping should be done to ArticleHeader/Article/BrandID field from the Source IDOC XML. This field would help to filter the Branded products(Foods) from the catalogue")
    private String brandId;

    @JsonProperty
    @Schema(description = "Brand description of the product . Mapping I0016/ArticleHeader/Article/BrandDesc")
    private String brandDesc;

    @JsonProperty
    @Schema(description = "Defines whether the article is foods, ClothingAndHome or both. Used to filter. Mapping I0016/ArticleHeader/AssortmentListType. A = ClothingAndHome, B=Food, C=Outlet")
    private ProductEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @Schema(description = "Price Band Category Description is the Price Band / Allocation to which the article belongs to - Good, Better , Best. Mapped from I016/ArticleHeader/Article/PriceBandCatDesc")
    private String priceBandCategoryDesc;

    @JsonProperty
    @Schema(description = "A stroke number groups a set of generic products, without considering the colour of the generic product. Mapping I0016/ArticleHeader/Article/Stroke")
    private String strokeNumber;

    @JsonProperty
    @Schema(description = "Link to the product hierarchy node at the product hierarchy level 8. Mapping I0016/ArticleHeader/Article/HierarchyLevel/HierarchyNode where HierarchyID = MS and HierarchyLevel = 8")
    private String hierarchyLevel8;

    @JsonProperty
    @Schema(description = "Colour code ID. Mapping I0016/ArticleHeader/Article/ColourCode")
    private String colourCode;

    @JsonProperty
    @Schema(description = "Colour Definition. TACTICAL mapping. Mapping I0016/ArticleHeader/Article/ColourDesc")
    private String colourDesc;

    @JsonProperty
    @Schema(description = "consumer information that would usually go on labels or on the website")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ConsumerInformation consumerInformation;

    @JsonProperty
    @Schema(description = "Indicates whether an article requires a barcode - loose oranges does not. Mapping I0016/ArticleHeader/Article/BarcodeReqInd. True is when x or X is present")
    private Boolean barcodeIndicator;

    @JsonProperty
    @Schema(description = "Size - used to define clothes product structure: Stroke, colour, size.  If no primary size exists drop this segment")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Size size;

    @JsonProperty
    @Schema(description = "TECHNICAL DEBT. TO BE REMOVED LATER Legacy Size definitions")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private LegacySize legacySize;

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Colour> colours;

    @JsonProperty
    @Schema(description = "Ecom exclusive product flag. Mapping I0016/ArticleHeader/Article/EcomExclDesc. True is YES (in any form of small and capital letters) everything else is false")
    private Boolean ecomExclusive;

    @JsonProperty
    @Schema(description = "Indication of the season, in which the trade item is available. This takes the latest effective date set which is in SAP, as this is an operational view. Historic data should come from reporting, and is not a repeating element.")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Season season;

    @JsonProperty
    @Schema(description = "Parameters used to define the shelf life. Used in Food and Beauty")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductLife productLife;

    @JsonProperty
    @Schema(description = "TECHNICAL DEBT. TO BE MOVED LATER - Used currently by foods to determine which countries the product can be sold to and the date to start the demand planning.")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<DemandPlanning> demandPlanning;

    @JsonProperty
    @Schema(description = "Defines consumable product dimensions, barcode and packaging - where UOM.UoM = Article.BaseUoM.")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Version> version;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductGroups groups;

    @JsonProperty
    @Schema(description = "Tax classification and category of the product")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Tax> tax;

    @JsonProperty
    @Schema(description = "Tactical - as we should have a style and colour grouping. This is  the description of the parent stroke")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<StrokeDescription> strokeDesc;

    @JsonProperty
    @Schema(description = "defines attributes for the store display or means of sale")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private StoreDisplaySales storeDisplaySales;

    @JsonProperty
    @Schema(description = "Defines any restrictions of the product")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductRestrictions productRestrictions;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private FreshChilled freshChilled;

    @JsonProperty
    @Schema(description = "Date when the product moved from status 5 (LIVE) to 6 (SUSPENDED). Mapping from I0016/ArticleHeader/Article/SuspendedDate")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate suspendedDate;

    @JsonProperty
    @Schema(description = "Imports and exports of trade items typically require classification codes to determine appropriate duties and tariffs e.g. CommodityCode (CCN)")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Customs customs;

    @JsonProperty
    @Schema(description = "Suppliers of the Product. Suppliers are set up at the generic level, and not exploded to the variant levels. Therefore the suppliers for a variant product is the union of the generic article suppliers and any variant ones.")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Supplier> suppliers;

    @JsonProperty
    @Schema(description = "Definition of any packs related to a product. This could  be display or replenishment pack. The UOMs LITRE, KG and EA define the consumable and not the pack so are omitted. The UOM POR defines a portion so also omitted")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Pack> pack;

    @JsonProperty
    @Schema(description = "Additional properties of a product")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductProperties properties;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Hierarchies hierarchies;

    @JsonProperty
    @Schema(description = "To find if the BOM component is a Raw Material or Sellable Unit, then the Product definition of the BOMProductID is required")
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

    public String getPriceBandCategoryDesc() {
        return priceBandCategoryDesc;
    }

    public void setPriceBandCategoryDesc(final String priceBandCategoryDesc) {
        this.priceBandCategoryDesc = priceBandCategoryDesc;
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
                .append(productDescriptions, product.productDescriptions)
                .append(baseTradeItemFormat, product.baseTradeItemFormat)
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
                .append(consumerInformation, product.consumerInformation)
                .append(size, product.size)
                .append(legacySize, product.legacySize)
                .append(colours, product.colours)
                .append(season, product.season)
                .append(productLife, product.productLife)
                .append(priceBandCategoryDesc, product.priceBandCategoryDesc)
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
                .append(priceBandCategoryDesc)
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
                .append("priceBandCategoryDesc", priceBandCategoryDesc)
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
                .append("priceBandCategoryDesc", priceBandCategoryDesc)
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
        @Schema(description = "Planned country for product - ISO 2 character standard. Mapped from I0016/ArticleHeader/Article/Site/Site where Z102 to GB, Z106 to IE, Z113 to FR, Z117 to NL, Z139 to BE. "
                + "This is equivalent to M35, therefore any M35 changes need to update this as well. Only sites starting with Z1 and Distribution Channel = 01 in M035 should be defined as countries, any other sites  numbers should be dropped")
        private String country;

        @JsonProperty(value = "status")
        @Schema(description = "Defines the planned status in the country.  Expected to be mandatory for foods form status 5, else issues in test system - so needs a separate test case. Mapped from I0016/ArticleHeader/Article/Site/RPType. ND is Not Planned, Z1 is active, Z2 is inactive")
        @Field(value = "demandPlanningStatus")
        private ProductEnums.Status demandPlanningStatus;

        @JsonProperty
        @Schema(description = "Date at which the planned status is expected to take effect. Mapped from I0016/ArticleHeader/Article/Site/EstimationDate. If the date provided is 0, then do not populate the field.")
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activationDate;

        @JsonProperty
        @Schema(description = "Defines the first into store date, for the main store in the country, for which this product will be active for ordering or was last made active for ordering  "
                + "Mapped from I0016/ArticleHeader/Article/Site/OrderStartDate when Article.Site.SiteSpecificArtStatus is Z7, else leave blank (SiteSpecificArtStatus Z7 implies that Foods product is active for ordering)")
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activeForOrderingStart;

        @JsonProperty
        @Schema(description = "Defines the last into store date, for the main store in the country, for which this product will be active for ordering or was last made active for ordering  "
                + "Mapped from I0016/ArticleHeader/Article/Site/OrderEndDate when Article.Site.SiteSpecificArtStatus is Z7, else leave blank  (SiteSpecificArtStatus Z7 implies that Foods product is active for ordering)")
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate activeForOrderingEnd;

        @JsonProperty
        @Schema(description = "Defines the sales profile the product is assigned to in the country.  Mapped from I0016/ArticleHeader/Article/Site/SalesProfile")
        private String salesProfile;

        @JsonProperty
        @Schema(description = "Defines the sales profile description in english only.  Mapped from I0016/ArticleHeader/Article/Site/salesProfileDesc")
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
        @Schema(description = "Defines the UPC. Mapping is from I0016/ArticleHeader/Article/UOM/EAN.IntlArticleNo when I0016/ArticleHeader/Article/UOM/EAN. IntlArticleNoCat is one of Z1, Z2, Z9, ZA, ZF.")
        @Field(value = "UPC")
        private String upc;

        /**
         * The EAN13 is set with only 13 digits.
         */
        @JsonProperty(value = "EAN13")
        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. Z4, Z5, Z6, Z7, Z8, ZE, ZI, ZV are EAN 13")
        @Field(value = "EAN13")
        private String ean13;

        @JsonProperty(value = "EAN8")
        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. ZB, ZC are EAN 8")
        @Field(value = "EAN8")
        private String ean8;


        @JsonProperty(value = "SHORTCODE")
        @Schema(description = "The actual barcode. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNo where UoM is the baseUoM IntlArticleNo the barcode value")
        @Field(value = "SHORTCODE")
        private String shortCode;

        @JsonProperty(value = "UPCA")
        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. ZD is UPC-A")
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
        @Schema(description = "This is the primary size description of the article.  Mapping IF productCategory = singleArticle AND Assortment Type = (A or C) then set to '1SIZE', ELSEIF I022/Payload/ZMDB_NCHRMAS01/IDOC/Z1MD_CABNM/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/Z1MD_W1RFOBJT/OBJ_DESC, "
                + "where language is english, Z1MD_CABNM/CHARTYP =1, Z1MD_W1RFNOD/NODE_NAME = I0016/ArticleHeader/Article/PrimSizeRange and Z1MD_W1RFNOD/NODE_LEVEL = 02, I0022/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/CSTFLD03 (last 2 chars due to I0016 CDF defn) = I0016/ArticleHeader/Article/PrimSizeIndex")
        @Field(value = "primarySizeDesc")
        private String primarySizeDesc;

        @JsonProperty(value = "primarySizePosition")
        @Schema(description = "This defines the sequence in which the variant primary sizes should be displayed (i0022 - SizePosition). Mapping IF productCategory = singleArticle AND Assortment Type = (A or C) then set to '1', "
                + "ELSEIF  I022/Payload/ZMDB_NCHRMAS01/IDOC/Z1MD_CABNM/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/CSTFLD04, where Z1MD_CABNM/CHARTYP =1, Z1MD_W1RFNOD/NODE_NAME = I0016/ArticleHeader/Article/PrimSizeRange and "
                + "Z1MD_W1RFNOD/NODE_LEVEL = 02, I0022/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/CSTFLD03 (last 2 chars due to I0016 CDF defn) = I0016/ArticleHeader/Article/PrimSizeIndex")
        @Field(value = "primarySizePosition")
        private Integer primarySizePosition;

        @JsonProperty(value = "secondarySizeDesc")
        @Schema(description = "This defines the sequence in which the variant secondary sizes should be should be displayed (i0022 - size position). Tactical Mapping I0016/ArticleHeader/Article/SecSizeIndex. "
                + "Strategic Mapping I022/Payload/ZMDB_NCHRMAS01/IDOC/Z1MD_CABNM/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/CSTFLD04, where Z1MD_CABNM/CHARTYP =2, Z1MD_W1RFNOD/NODE_NAME = I0016/article/SecSizeRange and "
                + "Z1MD_W1RFNOD/NODE_LEVEL = 02, I0022/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/CSTFLD03 (last 2 chars due to I0016 CDF defn) = I0016/ArticleHeader/Article/SecSizeIndex")
        @Field(value = "secondarySizeDesc")
        private String secondarySizeDesc;

        @JsonProperty(value = "secondarySizePosition")
        @Schema(description = "This defines the sequence in which the variant secondary sizes should be should be displayed (i0022 - size position). Tactical Mapping I0016/ArticleHeader/Article/SecSizeIndex. "
                + "Strategic Mapping I022/Payload/ZMDB_NCHRMAS01/IDOC/Z1MD_CABNM/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/CSTFLD04, where Z1MD_CABNM/CHARTYP =2, Z1MD_W1RFNOD/NODE_NAME = I0016/article/SecSizeRange and "
                + "Z1MD_W1RFNOD/NODE_LEVEL = 02, I0022/Z1MD_W1RFNOD/Z1MD_W1RFOBJ/CSTFLD03 (last 2 chars due to I0016 CDF defn) = I0016/ArticleHeader/Article/SecSizeIndex")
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
        @Schema(description = "Period for which the material will keep in total, that is, from the date of production to the shelf life expiration date. Mapping  I0016/ArticleHeader/Article/TotalShelfLife")
        private String totalShelfLife;

        @JsonProperty
        @Schema(description = "The period indicator specifies the unit of measurement for a period. Mapping  I0016/ArticleHeader/Article/SLEDPeriodInd, where H=Hour, D=Day, W=Week, M=Month, Y=Year")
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
            sb.append("totalShelfLife='").append(totalShelfLife).append('\'');
            sb.append(", periodIndicator=").append(periodIndicator);
            sb.append('}');
            return sb.toString();
        }
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class ConsumerInformation {

        @JsonProperty
        @Schema(description = "Percentage of alcohol contained in the base unit trade item. Includes decimal point e.g. 12.5. Mapping I0016/ArticleHeader/Article/AlcoholPercentage")
        private Double alcoholPercentage;

        @JsonProperty
        @Schema(description = "This is the number of portions that this consumable product contains. Where I0016/ArticleHeader/Article/UOM/UoM equals POR, map the value of (UoMToBaseUoMDenominator divided by UoMToBaseUoMNumerator  within the same segment)")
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

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class Pack {

        @JsonProperty
        @Schema(description = "Unique ID of the pack type which would be used for ordering and stock keeping. Suppliers with their own barcodes may deliver with a different STIG. "
                + "Mapping  I0016/ArticleHeader/Article/ArticleNo concatenated with I0016/ArticleHeader/Article/UOM/UoM (e.g. 000000021200085001DIS) where UOM/UoM not equal to L, KG, EA or POR")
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
