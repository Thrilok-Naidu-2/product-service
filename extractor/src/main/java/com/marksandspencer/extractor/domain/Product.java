package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"productId",
		"name",
		"description",
		"department"
		})
@XmlType(propOrder = {
		"productId",
		"name",
		"description",
		"department"
		})
@XmlRootElement(name = "product")
// This is the annotation for MongoDB
@Document(collection = "Product")
public class Product {

	@JsonProperty
	@Id
	@XStreamAlias("ProductId")
	private String productId;

	/**
	 * Please note the attributes below are used here for examples.
	 * They are not (necessarily) representative of actual product attributes.
	 */
	@JsonProperty
	@XStreamAlias("Name")
	private String name;

	@JsonProperty
	@XStreamAlias("Description")
	private String description;

	@JsonProperty
	@XStreamAlias("Department")
	private String department;

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public String getName() {
		return name;
	}

	public void setName(final String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(final String description) {
		this.description = description;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(final String department) {
		this.department = department;
	}

	@Override
	public String toString() {
		return "Product{"
				+ "productId='" + productId + '\''
				+ ", name='" + name + '\''
				+ ", description='" + description + '\''
				+ ", department='" + department + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		final Product product = (Product) o;

		if (!productId.equals(product.productId)) return false;
		if (!name.equals(product.name)) return false;
		if (!description.equals(product.description)) return false;
		return department.equals(product.department);
	}

	@Override
	public int hashCode() {
		int result = productId.hashCode();
		result = 31 * result + name.hashCode();
		result = 31 * result + description.hashCode();
		result = 31 * result + department.hashCode();
		return result;
	}
}
