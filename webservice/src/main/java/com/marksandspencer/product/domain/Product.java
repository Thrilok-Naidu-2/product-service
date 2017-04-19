package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
		"department",
        "productType",
        "dimensions",
        "productHierarchy",
        "barcode",
        "merchandisingHierarchy",
        "status",
        "otherProducts"
		})
@XmlType(propOrder = {
		"productId",
		"name",
		"description",
		"department",
        "productType",
        "dimensions",
        "productHierarchy",
        "barcode",
        "merchandisingHierarchy",
        "status",
        "otherProducts"
		})
@XmlRootElement(name = "product")
// This is the annotation for MongoDB
@Document(collection = "Product")
public class Product {

	@JsonProperty("productId")
	@Id
	private String productId;

	@JsonProperty("name")
	private String name;

	@JsonProperty("description")
	private String description;

    @JsonProperty("department")
    private String department;

    @JsonProperty("productType")
    private String productType;

    @JsonProperty("dimensions")
    private String dimensions;

    @JsonProperty("productHierarchy")
    private String productHierarchy;

    @JsonProperty("barcode")
    private String barcode;

    @JsonProperty("merchandisingHierarchy")
    private String merchandisingHierarchy;

    @JsonProperty("status")
    private String status;

    @JsonProperty("otherProducts")
    private String otherProducts;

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

	public String getProductType() {
		return productType;
	}

	public void setProductType(final String productType) {
		this.productType = productType;
	}

	public String getDimensions() {
		return dimensions;
	}

	public void setDimensions(final String dimensions) {
		this.dimensions = dimensions;
	}

	public String getProductHierarchy() {
		return productHierarchy;
	}

	public void setProductHierarchy(final String productHierarchy) {
		this.productHierarchy = productHierarchy;
	}

	public String getBarcode() {
		return barcode;
	}

	public void setBarcode(final String barcode) {
		this.barcode = barcode;
	}

	public String getMerchandisingHierarchy() {
		return merchandisingHierarchy;
	}

	public void setMerchandisingHierarchy(final String merchandisingHierarchy) {
		this.merchandisingHierarchy = merchandisingHierarchy;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(final String status) {
		this.status = status;
	}

	public String getOtherProducts() {
		return otherProducts;
	}

	public void setOtherProducts(final String otherProducts) {
		this.otherProducts = otherProducts;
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

        if (getProductId() != null ? !getProductId().equals(product.getProductId()) : product.getProductId() != null) {
            return false;
        }
        if (getName() != null ? !getName().equals(product.getName()) : product.getName() != null) {
            return false;
        }
        if (getDescription() != null ? !getDescription().equals(product.getDescription()) : product.getDescription() != null) {
            return false;
        }
        if (getDepartment() != null ? !getDepartment().equals(product.getDepartment()) : product.getDepartment() != null) {
            return false;
        }
        if (getProductType() != null ? !getProductType().equals(product.getProductType()) : product.getProductType() != null) {
            return false;
        }
        if (getDimensions() != null ? !getDimensions().equals(product.getDimensions()) : product.getDimensions() != null) {
            return false;
        }
        if (getProductHierarchy() != null ? !getProductHierarchy().equals(product.getProductHierarchy()) : product.getProductHierarchy() != null) {
            return false;
        }
        if (getBarcode() != null ? !getBarcode().equals(product.getBarcode()) : product.getBarcode() != null) {
            return false;
        }
        if (getMerchandisingHierarchy() != null ? !getMerchandisingHierarchy().equals(product.getMerchandisingHierarchy()) : product.getMerchandisingHierarchy() != null) {
            return false;
        }
        if (getStatus() != null ? !getStatus().equals(product.getStatus()) : product.getStatus() != null) {
            return false;
        }
        return getOtherProducts() != null ? getOtherProducts().equals(product.getOtherProducts()) : product.getOtherProducts() == null;
    }

    @Override
    public int hashCode() {
        int result = getProductId() != null ? getProductId().hashCode() : 0;
        result = 31 * result + (getName() != null ? getName().hashCode() : 0);
        result = 31 * result + (getDescription() != null ? getDescription().hashCode() : 0);
        result = 31 * result + (getDepartment() != null ? getDepartment().hashCode() : 0);
        result = 31 * result + (getProductType() != null ? getProductType().hashCode() : 0);
        result = 31 * result + (getDimensions() != null ? getDimensions().hashCode() : 0);
        result = 31 * result + (getProductHierarchy() != null ? getProductHierarchy().hashCode() : 0);
        result = 31 * result + (getBarcode() != null ? getBarcode().hashCode() : 0);
        result = 31 * result + (getMerchandisingHierarchy() != null ? getMerchandisingHierarchy().hashCode() : 0);
        result = 31 * result + (getStatus() != null ? getStatus().hashCode() : 0);
        result = 31 * result + (getOtherProducts() != null ? getOtherProducts().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Product{"
		        + "productId='" + productId + '\''
		        + ", name='" + name + '\''
		        + ", description='" + description + '\''
		        + ", department='" + department + '\''
		        + ", productType='" + productType + '\''
		        + ", dimensions='" + dimensions + '\''
		        + ", productHierarchy='" + productHierarchy + '\''
		        + ", barcode='" + barcode + '\''
		        + ", merchandisingHierarchy='" + merchandisingHierarchy + '\''
		        + ", status='" + status + '\''
		        + ", otherProducts='" + otherProducts + '\''
		        + '}';
    }
}
