package com.marksandspencer.extractor.domain.persistence;


public class ProductSeason {

	private String seasonCode;

	private String seasonYear;

	public String getSeasonCode() {
		return seasonCode;
	}

	public void setSeasonCode(final String seasonCode) {
		this.seasonCode = seasonCode;
	}

	public String getSeasonYear() {
		return seasonYear;
	}

	public void setSeasonYear(final String seasonYear) {
		this.seasonYear = seasonYear;
	}

	public ProductSeason(final String seasonCode, final String seasonYear) {
		this.seasonCode = seasonCode;
		this.seasonYear = seasonYear;
	}

	@Override
	public String toString() {
		return "ProductSeason{"
				+ "seasonCode='" + seasonCode + '\''
				+ ", seasonYear='" + seasonYear + '\''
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

		if (seasonCode != null ? !seasonCode.equals(that.seasonCode) : that.seasonCode != null) {
			return false;
		}
		return seasonYear != null ? seasonYear.equals(that.seasonYear) : that.seasonYear == null;
	}

	@Override
	public int hashCode() {
		int result = seasonCode != null ? seasonCode.hashCode() : 0;
		result = 31 * result + (seasonYear != null ? seasonYear.hashCode() : 0);
		return result;
	}

	/*public int compareTo(Season compareSeason){
		    boolean isThisLessThan = false;
		    if ((new Integer(this.seasonYear)) >  (new Integer(compareSeason.getSeasonYear()))){
		        isThisLessThan = false;
            }
            else if ((new Integer(this.seasonYear)) <  (new Integer(compareSeason.getSeasonYear()))){
		        isThisLessThan = true;
            }
            else if ((new Integer(this.seasonYear)) ==  (new Integer(compareSeason.getSeasonYear()))){
		        // compare seasons
                if (this.getSeason().equalsIgnoreCase(compareSeason.getSeason())){
                    isThisLessThan = false;
                }
                else if (this.getSeason().equals(Product.SeasonCode.WI)

            }
        }*/
}
