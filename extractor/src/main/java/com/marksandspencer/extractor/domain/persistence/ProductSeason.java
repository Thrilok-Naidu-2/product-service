package com.marksandspencer.extractor.domain.persistence;


public class ProductSeason {

	private Product.SeasonCode seasonCode;

	private String seasonYear;

	public ProductSeason(Product.SeasonCode season, String year) {
		this.setSeason(season);
		this.setSeasonYear(year);

	}

	public String toString() {
		return  getSeasonCode() + getSeasonYear();
	}

	public Product.SeasonCode getSeasonCode() {
		return seasonCode;
	}

	public void setSeason(Product.SeasonCode season) {
		this.seasonCode = season;
	}

	public String getSeasonYear() {
		return seasonYear;
	}

	public void setSeasonYear( String seasonYear) {
		this.seasonYear = seasonYear;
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
