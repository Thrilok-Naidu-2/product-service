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

/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"parentArticleNo",
		"articleType",
		"merchandiseCat",
		"articleNo",
		"articleCategory",
		"createdTimestamp",
		"createdOn",
		"lastChange",
		"weight",
		"articleDescription"
		})
@XmlType(propOrder = {
		"parentArticleNo",
		"articleType",
		"merchandiseCat",
		"articleNo",
		"articleCategory",
		"createdTimestamp",
		"createdOn",
		"lastChange",
		"weight",
		"articleDescription"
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
	@DiffIgnore
	private ArticleDescription articleDescription;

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

	public ArticleDescription getArticleDescription() {
		return articleDescription;
	}

	public void setArticleDescription(final ArticleDescription articleDescription) {
		this.articleDescription = articleDescription;
	}

	@Override
	public String toString() {
		return "Product{"
				+ "parentArticleNo='" + parentArticleNo + '\''
				+ "articleType='" + articleType + '\''
				+ "merchandiseCat='" + merchandiseCat + '\''
				+ "articleNo='" + articleNo + '\''
				+ "articleCategory='" + articleCategory + '\''
				+ "createdTimestamp='" + createdTimestamp + '\''
				+ "createdOn='" + createdOn + '\''
				+ "lastChange='" + lastChange + '\''
				+ "weight='" + weight + '\''
				+ "articleDescription='" + articleDescription + '\''
				+ '}';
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

		return new EqualsBuilder()
				.append(parentArticleNo, product.parentArticleNo)
				.append(articleType, product.articleType)
				.append(merchandiseCat, product.merchandiseCat)
				.append(articleNo, product.articleNo)
				.append(articleCategory, product.articleCategory)
				.append(createdTimestamp, product.createdTimestamp)
				.append(createdOn, product.createdOn)
				.append(lastChange, product.lastChange)
				.append(weight, product.weight)
				.append(articleDescription, product.articleDescription)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(parentArticleNo)
				.append(articleType)
				.append(merchandiseCat)
				.append(articleNo)
				.append(articleCategory)
				.append(createdTimestamp)
				.append(createdOn)
				.append(lastChange)
				.append(weight)
				.append(articleDescription)
				.toHashCode();
	}

}
