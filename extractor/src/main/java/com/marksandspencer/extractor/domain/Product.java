package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "articleNo",
        "articleDescription",
        "articleCategory",
        "weight",
        "parentArticleNo",
        "merchandiseCat",
        "UoM",
        "creationStatus",
        "articleType",
        "createdTimestamp",
        "createdOn",
        "lastChange"
})
@XmlType(propOrder = {
        "articleNo",
        "articleDescription",
        "articleCategory",
        "weight",
        "parentArticleNo",
        "merchandiseCat",
        "uoM",
        "creationStatus",
        "articleType",
        "createdTimestamp",
        "createdOn",
        "lastChange"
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
    @XStreamAlias("UoM")
    private String uoM;

    @JsonProperty
    @XStreamAlias("CreationStatus")
    private String creationStatus;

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

    public String getUoM() {
        return uoM;
    }

    public void setUoM(String uoM) {
        this.uoM = uoM;
    }

    public String getCreationStatus() {
        return creationStatus;
    }

    public void setCreationStatus(String creationStatus) {
        this.creationStatus = creationStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Product product = (Product) o;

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
        if (getUoM() != null ? !getUoM().equals(product.getUoM()) : product.getUoM() != null) {
            return false;
        }
        return getCreationStatus() != null ? getCreationStatus().equals(product.getCreationStatus()) : product.getCreationStatus() == null;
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
        result = 31 * result + (getUoM() != null ? getUoM().hashCode() : 0);
        result = 31 * result + (getCreationStatus() != null ? getCreationStatus().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Product{" +
                "articleNo='" + articleNo + '\'' +
                ", parentArticleNo='" + parentArticleNo + '\'' +
                ", articleType='" + articleType + '\'' +
                ", merchandiseCat='" + merchandiseCat + '\'' +
                ", articleCategory='" + articleCategory + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                ", createdOn=" + createdOn +
                ", lastChange=" + lastChange +
                ", weight='" + weight + '\'' +
                ", articleDescription='" + articleDescription + '\'' +
                ", UoM='" + uoM + '\'' +
                ", creationStatus='" + creationStatus + '\'' +
                '}';
    }
}
