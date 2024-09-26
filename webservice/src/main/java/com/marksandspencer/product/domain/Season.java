package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Season {

    @JsonProperty
    @Schema(description = "Identifies the season in the GM Merchandising Planning calendar. Mapping  I0016/ArticleHeader/Article/Season - first two chars and mapping to enum values i.e. SP = Spring")
    private String season;

    @JsonProperty
    @Schema(description = "The planning year (or contract year). Also used for vintage year of product. Mapping  I0016/ArticleHeader/Article/SeasonYear")
    private String year;

    public Season(final String season, final String year) {
        this.season = season;
        this.year = year;
    }

    public String getSeason() {
        return season;
    }

    public String getYear() {
        return year;
    }

    public void setYear(final String year) {
        this.year = year;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {

            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final Season season1 = (Season) object;

        if (season != season1.season) {
            return false;
        }
        return year.equals(season1.year);
    }

    @Override
    public int hashCode() {
        int result = season.hashCode();
        result = 31 * result + year.hashCode();
        return result;
    }

    public void setSeason(final String season) {
        this.season = season;
    }

    @Override
    public String toString() {
        return "Season{"
                + "season='" + season + '\''
                + ", year='" + year + '\''
                + '}';

    }

}
