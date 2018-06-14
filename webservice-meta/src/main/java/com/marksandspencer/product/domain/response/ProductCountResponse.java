package com.marksandspencer.product.domain.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

/**
 * Used to make consistent response for json .
 */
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
