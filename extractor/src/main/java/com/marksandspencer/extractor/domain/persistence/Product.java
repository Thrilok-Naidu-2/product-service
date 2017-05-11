package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(
        {
        "articleNo",
        "articleDescription",
        "articleCategory",
        "weight",
        "parentArticleNo",
        "merchandiseCat",
        "barcode",
        "status",
        "articleType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber"
        })
@XmlType(propOrder =
        {
        "articleNo",
        "articleDescription",
        "articleCategory",
        "weight",
        "parentArticleNo",
        "merchandiseCat",
        "barcode",
        "status",
        "articleType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber"
        })
@XmlRootElement(name = "Article")
// This is the annotation for MongoDB
@Document(collection = "Product")
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @XStreamAlias("ArticleNo")
    @Id
    private String articleNo;

    @JsonProperty
    @XStreamAlias("ParentArticleNo")
    private String parentArticleNo;

    @JsonProperty
    @XStreamAlias("ArticleType")
    private String articleType;

    @JsonProperty
    @XStreamAlias("MerchandiseCat")
    private String merchandiseCat;

    @JsonProperty
    @XStreamAlias("ArticleCategory")
    private String articleCategory;

	@JsonProperty
	@XStreamAlias("CreatedTimestamp")
	@DiffIgnore
	private LocalDateTime createdTimestamp;

	@JsonProperty
	@XStreamAlias("CreatedOn")
	@DiffIgnore
	private LocalDate createdOn;

	@JsonProperty
	@XStreamAlias("LastChange")
	@DiffIgnore
	private LocalDate lastChange;

	@JsonProperty
	@XStreamAlias("Weight")
	private String weight;

    @JsonProperty
    @XStreamAlias("ArticleDescription")
    private String articleDescription;

    @JsonProperty
    @XStreamAlias("Barcode")
    private String barcode;

    @JsonProperty
    @XStreamAlias("Status")
    private String status;

    @JsonProperty
    @XStreamAlias("strokeNumber")
    private String strokeNumber;

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(final String articleNo) {
        this.articleNo = articleNo;
    }

    public String getParentArticleNo() {
        return parentArticleNo;
    }

    public void setParentArticleNo(final String parentArticleNo) {
        this.parentArticleNo = parentArticleNo;
    }

    public String getArticleType() {
        return articleType;
    }

    public void setArticleType(final String articleType) {
        this.articleType = articleType;
    }

    public String getMerchandiseCat() {
        return merchandiseCat;
    }

    public void setMerchandiseCat(final String merchandiseCat) {
        this.merchandiseCat = merchandiseCat;
    }

    public String getArticleCategory() {
        return articleCategory;
    }

    public void setArticleCategory(final String articleCategory) {
        this.articleCategory = articleCategory;
    }

    public LocalDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(final LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(final LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    public LocalDate getLastChange() {
        return lastChange;
    }

    public void setLastChange(final LocalDate lastChange) {
        this.lastChange = lastChange;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(final String weight) {
        this.weight = weight;
    }

    public String getArticleDescription() {
        return articleDescription;
    }

    public void setArticleDescription(final String articleDescription) {
        this.articleDescription = articleDescription;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(final String barcode) {
        this.barcode = barcode;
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

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final Product product = (Product) o;

        if (getArticleNo() != null ? !getArticleNo().equals(product.getArticleNo()) : product.getArticleNo() != null) {
            return false;
        }
        if (getParentArticleNo() != null ? !getParentArticleNo().equals(product.getParentArticleNo()) : product.getParentArticleNo() != null) {
            return false;
        }
        if (getArticleType() != null ? !getArticleType().equals(product.getArticleType()) : product.getArticleType() != null) {
            return false;
        }
        if (getMerchandiseCat() != null ? !getMerchandiseCat().equals(product.getMerchandiseCat()) : product.getMerchandiseCat() != null) {
            return false;
        }
        if (getArticleCategory() != null ? !getArticleCategory().equals(product.getArticleCategory()) : product.getArticleCategory() != null) {
            return false;
        }
        if (getCreatedTimestamp() != null ? !getCreatedTimestamp().equals(product.getCreatedTimestamp()) : product.getCreatedTimestamp() != null) {
            return false;
        }
        if (getCreatedOn() != null ? !getCreatedOn().equals(product.getCreatedOn()) : product.getCreatedOn() != null) {
            return false;
        }
        if (getLastChange() != null ? !getLastChange().equals(product.getLastChange()) : product.getLastChange() != null) {
            return false;
        }
        if (getWeight() != null ? !getWeight().equals(product.getWeight()) : product.getWeight() != null) {
            return false;
        }
        if (getArticleDescription() != null ? !getArticleDescription().equals(product.getArticleDescription()) : product.getArticleDescription() != null) {
            return false;
        }
        if (getBarcode() != null ? !getBarcode().equals(product.getBarcode()) : product.getBarcode() != null) {
            return false;
        }
        if (getStatus() != null ? !getStatus().equals(product.getStatus()) : product.getStatus() != null) return false;
        return getStrokeNumber() != null ? getStrokeNumber().equals(product.getStrokeNumber()) : product.getStrokeNumber() == null;
    }

    @Override
    public int hashCode() {
        int result = getArticleNo() != null ? getArticleNo().hashCode() : 0;
        result = 31 * result + (getParentArticleNo() != null ? getParentArticleNo().hashCode() : 0);
        result = 31 * result + (getArticleType() != null ? getArticleType().hashCode() : 0);
        result = 31 * result + (getMerchandiseCat() != null ? getMerchandiseCat().hashCode() : 0);
        result = 31 * result + (getArticleCategory() != null ? getArticleCategory().hashCode() : 0);
        result = 31 * result + (getCreatedTimestamp() != null ? getCreatedTimestamp().hashCode() : 0);
        result = 31 * result + (getCreatedOn() != null ? getCreatedOn().hashCode() : 0);
        result = 31 * result + (getLastChange() != null ? getLastChange().hashCode() : 0);
        result = 31 * result + (getWeight() != null ? getWeight().hashCode() : 0);
        result = 31 * result + (getArticleDescription() != null ? getArticleDescription().hashCode() : 0);
        result = 31 * result + (getBarcode() != null ? getBarcode().hashCode() : 0);
        result = 31 * result + (getStatus() != null ? getStatus().hashCode() : 0);
        result = 31 * result + (getStrokeNumber() != null ? getStrokeNumber().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Product{"
                + "articleNo='" + articleNo + '\''
                + ", parentArticleNo='" + parentArticleNo + '\''
                + ", articleType='" + articleType + '\''
                + ", merchandiseCat='" + merchandiseCat + '\''
                + ", articleCategory='" + articleCategory + '\''
                + ", createdTimestamp=" + createdTimestamp
                + ", createdOn=" + createdOn
                + ", lastChange=" + lastChange
                + ", weight='" + weight + '\''
                + ", articleDescription='" + articleDescription + '\''
                + ", barcode='" + barcode + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + '}';
    }
}
