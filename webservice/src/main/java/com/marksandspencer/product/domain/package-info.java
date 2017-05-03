@XmlSchema(
        namespace="http://www.marks-and-spencer.com/Schemas/Article",
        elementFormDefault = javax.xml.bind.annotation.XmlNsForm.QUALIFIED,
        xmlns={
                @XmlNs(prefix="mns", namespaceURI="http://www.marks-and-spencer.com/Schemas/ArticleList"),
                @XmlNs(prefix="passenger", namespaceURI="http://mycompany/passenger")
        }
)
/**
 * Created by c2048543 on 03/05/2017.
 */
package com.marksandspencer.product.domain;

import javax.xml.bind.annotation.XmlNs;
import javax.xml.bind.annotation.XmlSchema;