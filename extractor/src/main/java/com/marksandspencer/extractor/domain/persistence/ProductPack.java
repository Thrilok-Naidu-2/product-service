package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.ProductPackEnums.TradeItemFormat;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{applicationConfig.getPackCollectionName()}")
public class ProductPack {

	@JsonProperty
	@Id
	@Field(value = "_id")
	private String packID;

	@JsonProperty
	private String productId;

	@JsonProperty
	private TradeItemFormat tradeItemFormat;

	@JsonProperty
	private int quantityUnits;

	@JsonProperty
	private List<PackVersion> packVersion;

	@JsonProperty
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	private Instant lastUpdatedSource;

	public String getPackID() {
		return packID;
	}

	public void setPackID(final String packID) {
		this.packID = packID;
	}

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public ProductPackEnums.TradeItemFormat getTradeItemFormat() {
		return tradeItemFormat;
	}

	public void setTradeItemFormat(final ProductPackEnums.TradeItemFormat tradeItemFormat) {
		this.tradeItemFormat = tradeItemFormat;
	}

	public int getQuantityUnits() {
		return quantityUnits;
	}

	public void setQuantityUnits(final int quantityUnits) {
		this.quantityUnits = quantityUnits;
	}

	public List<PackVersion> getPackVersion() {
		return packVersion;
	}

	public void setPackVersion(final List<PackVersion> packVersion) {
		this.packVersion = packVersion;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(final Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
	}

	public static class PackVersion {

		@JsonProperty
		private int version;

		@JsonProperty
		private String depth;

		@JsonProperty
		private String height;

		@JsonProperty
		private String width;

		@JsonProperty
		private String unitsOfDimension;

		@JsonProperty
		private String netWeight;

		@JsonProperty
		private String grossWeight;

		@JsonProperty
		private String unitsOfWeight;

		@JsonProperty
		private String volume;

		@JsonProperty
		private String unitsOfVolume;

		@JsonProperty
		private Barcodes barcodes;

		public int getVersion() {
			return version;
		}

		public void setVersion(final int version) {
			this.version = version;
		}

		public String getDepth() {
			return depth;
		}

		public void setDepth(final String depth) {
			this.depth = depth;
		}

		public String getHeight() {
			return height;
		}

		public void setHeight(final String height) {
			this.height = height;
		}

		public String getWidth() {
			return width;
		}

		public void setWidth(final String width) {
			this.width = width;
		}

		public String getUnitsOfDimension() {
			return unitsOfDimension;
		}

		public void setUnitsOfDimension(final String unitsOfDimension) {
			this.unitsOfDimension = unitsOfDimension;
		}

		public String getNetWeight() {
			return netWeight;
		}

		public void setNetWeight(final String netWeight) {
			this.netWeight = netWeight;
		}

		public String getGrossWeight() {
			return grossWeight;
		}

		public void setGrossWeight(final String grossWeight) {
			this.grossWeight = grossWeight;
		}

		public String getUnitsOfWeight() {
			return unitsOfWeight;
		}

		public void setUnitsOfWeight(final String unitsOfWeight) {
			this.unitsOfWeight = unitsOfWeight;
		}

		public String getVolume() {
			return volume;
		}

		public void setVolume(final String volume) {
			this.volume = volume;
		}

		public String getUnitsOfVolume() {
			return unitsOfVolume;
		}

		public void setUnitsOfVolume(final String unitsOfVolume) {
			this.unitsOfVolume = unitsOfVolume;
		}

		public Barcodes getBarcodes() {
			return barcodes;
		}

		public void setBarcodes(final Barcodes barcodes) {
			this.barcodes = barcodes;
		}
	}

	public static class Barcodes {

		@JsonProperty
		private List<String> gTIN;

		public List<String> getgTIN() {
			return gTIN;
		}

		public void setgTIN(final List<String> gTIN) {
			this.gTIN = gTIN;
		}
	}
}


