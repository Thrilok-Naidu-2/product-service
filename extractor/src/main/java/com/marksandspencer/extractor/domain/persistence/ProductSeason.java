package com.marksandspencer.extractor.domain.persistence;


public class ProductSeason {

	private Product.SeasonCode season;

	private String year;

	public Product.SeasonCode getSeason() {
		return season;
	}

	public void setSeason(final Product.SeasonCode season) {
		this.season = season;
	}

	public String getYear() {
		return year;
	}

	public void setYear(final String year) {
		this.year = year;
	}

	public ProductSeason(final Product.SeasonCode season, final String year) {
		this.season = season;
		this.year = year;
	}

	@Override
	public String toString() {
		return "ProductSeason{"
				+ "season='" + season + '\''
				+ ", year='" + year + '\''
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

		final ProductSeason that = (ProductSeason) o;

		if (season != null ? !season.equals(that.season) : that.season != null) {
			return false;
		}
		return year != null ? year.equals(that.year) : that.year == null;
	}

	@Override
	public int hashCode() {
		int result = season != null ? season.hashCode() : 0;
		result = 31 * result + (year != null ? year.hashCode() : 0);
		return result;
	}

}
