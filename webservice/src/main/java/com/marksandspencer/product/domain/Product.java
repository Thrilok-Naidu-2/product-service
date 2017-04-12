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

	@JsonProperty
	@Id
	private String productId;

	@JsonProperty
	private String name;

	@JsonProperty
	private String description;

    @JsonProperty
    private String department;

    @JsonProperty
     private String productType;

    @JsonProperty
     private String dimensions;

    @JsonProperty 
    private String productHierarchy;

    @JsonProperty 
    private String barcode;

    @JsonProperty
     private String merchandisingHierarchy;

    @JsonProperty
     private String status;

    @JsonProperty 
    private String otherProducts;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public String getProductHierarchy() {
        return productHierarchy;
    }

    public void setProductHierarchy(String productHierarchy) {
        this.productHierarchy = productHierarchy;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getMerchandisingHierarchy() {
        return merchandisingHierarchy;
    }

    public void setMerchandisingHierarchy(String merchandisingHierarchy) {
        this.merchandisingHierarchy = merchandisingHierarchy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOtherProducts() {
        return otherProducts;
    }

    public void setOtherProducts(String otherProducts) {
        this.otherProducts = otherProducts;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        if (!super.equals(object)) {
            return false;
        }

        Product product = (Product) object;

        if (productId != null ? !productId.equals(product.productId) : product.productId != null) {
            return false;
        }
        if (name != null ? !name.equals(product.name) : product.name != null) {
            return false;
        }
        if (description != null ? !description.equals(product.description) : product.description != null) {
            return false;
        }
        if (department != null ? !department.equals(product.department) : product.department != null) {
            return false;
        }
        if (productType != null ? !productType.equals(product.productType) : product.productType != null) {
            return false;
        }
        if (dimensions != null ? !dimensions.equals(product.dimensions) : product.dimensions != null) {
            return false;
        }
        if (productHierarchy != null ? !productHierarchy.equals(product.productHierarchy) : product.productHierarchy != null) {
            return false;
        }
        if (barcode != null ? !barcode.equals(product.barcode) : product.barcode != null) {
            return false;
        }
        if (merchandisingHierarchy != null ? !merchandisingHierarchy.equals(product.merchandisingHierarchy) : product.merchandisingHierarchy != null) {
            return false;
        }
        if (status != null ? !status.equals(product.status) : product.status != null) {
            return false;
        }
        if (otherProducts != null ? !otherProducts.equals(product.otherProducts) : product.otherProducts != null) {
            return false;
        }

        return true;
    }

    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (productId != null ? productId.hashCode() : 0);
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (description != null ? description.hashCode() : 0);
        result = 31 * result + (department != null ? department.hashCode() : 0);
        result = 31 * result + (productType != null ? productType.hashCode() : 0);
        result = 31 * result + (dimensions != null ? dimensions.hashCode() : 0);
        result = 31 * result + (productHierarchy != null ? productHierarchy.hashCode() : 0);
        result = 31 * result + (barcode != null ? barcode.hashCode() : 0);
        result = 31 * result + (merchandisingHierarchy != null ? merchandisingHierarchy.hashCode() : 0);
        result = 31 * result + (status != null ? status.hashCode() : 0);
        result = 31 * result + (otherProducts != null ? otherProducts.hashCode() : 0);
        return result;
    }

    @java.lang.Override
    public java.lang.String toString() {
        return "Product{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", department='" + department + '\'' +
                ", productType='" + productType + '\'' +
                ", dimensions='" + dimensions + '\'' +
                ", productHierarchy='" + productHierarchy + '\'' +
                ", barcode='" + barcode + '\'' +
                ", merchandisingHierarchy='" + merchandisingHierarchy + '\'' +
                ", status='" + status + '\'' +
                ", otherProducts='" + otherProducts + '\'' +
                '}';
    }
}
