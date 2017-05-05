package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlType;

/**
 * Created by b8966378 on 19/04/2017.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "function",
        "articleDesc"
        })
@XmlType(propOrder = {
        "function",
        "articleDesc"
        })
public class ArticleDescription {
    @JsonProperty
    @XStreamAlias("Function")
    private String function;

    @JsonProperty
    @XStreamAlias("ArticleDesc")
    private String articleDesc;

    public String getFunction() {
        return function;
    }

    public void setFunction(final String function) {
        this.function = function;
    }

    public String getArticleDesc() {
        return articleDesc;
    }

    public void setArticleDesc(final String articleDesc) {
        this.articleDesc = articleDesc;
    }
}
