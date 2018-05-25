package com.marksandspencer.product.domain.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import javax.xml.bind.annotation.XmlRootElement;

/**
 * Used to make consistent response for json or xml.
 */
@XmlRootElement(name = "productCount")
@JsonRootName(value = "productCount")
public class ProductCountResponse {

	/**
	 * The count.
	 */
	@JsonProperty

	private long count;

	public ProductCountResponse(final long count) {
		this.count = count;
	}

	@Override
	public String toString() {
		return "ProductCountResponse{"
				+ "count=" + count
				+ '}';
	}

	public long getCount() {
		return count;
	}

	public void setCount(final long count) {
		this.count = count;
	}
}
