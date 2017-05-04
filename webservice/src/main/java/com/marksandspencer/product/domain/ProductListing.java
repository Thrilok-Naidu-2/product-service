package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"articleNo",
		"articleDescription",
        "articleType"
		})
@XmlType(propOrder = {
		"articleNo",
		"articleDescription",
        "articleType"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class ProductListing {

	@JsonProperty
	private String articleNo;

	@JsonProperty
	private String articleDescription;

    @JsonProperty
    private String articleType;

	public ProductListing() {
	}

    public ProductListing(final String articleNo, final String articleDescription, final String articleType) {
        this.articleNo = articleNo;
        this.articleDescription = articleDescription;
        this.articleType = articleType;
    }

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(final String articleNo) {
        this.articleNo = articleNo;
    }

    public String getArticleDescription() {
        return articleDescription;
    }

    public void setArticleDescription(final String articleDescription) {
        this.articleDescription = articleDescription;
    }

    public String getArticleType() {
        return articleType;
    }

    public void setArticleType(final String articleType) {
        this.articleType = articleType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductListing that = (ProductListing) o;

        if (getArticleNo() != null ? !getArticleNo().equals(that.getArticleNo()) : that.getArticleNo() != null) {
            return false;
        }
        if (getArticleDescription() != null ? !getArticleDescription().equals(that.getArticleDescription()) : that.getArticleDescription() != null) {
            return false;
        }
        return getArticleType() != null ? getArticleType().equals(that.getArticleType()) : that.getArticleType() == null;
    }

    @Override
    public int hashCode() {
        int result = getArticleNo() != null ? getArticleNo().hashCode() : 0;
        result = 31 * result + (getArticleDescription() != null ? getArticleDescription().hashCode() : 0);
        result = 31 * result + (getArticleType() != null ? getArticleType().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "ProductListing{"
                + "articleNo='" + articleNo + '\''
                + ", articleDescription='" + articleDescription + '\''
                + ", articleType='" + articleType + '\''
                + '}';
    }
}
