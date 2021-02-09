package com.marksandspencer.extractor.factory;


import java.time.Instant;


import com.marksandspencer.extractor.domain.event.Product;
import com.marksandspencer.extractor.domain.event.ProductEvent;


public class ProductEventFactory {

	private static final String SOURCE_PATH = "/api/products/v1";

	private static final String GET_PRODUCT_PATH = "/api/products/v1/id/";

	private static final String CONTENT_TYPE = "application/json";

	private static final String IDOC = "0000001973169098";

	private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

	public static ProductEvent buildProductEvent() {

		Product product = ProductFactory.getDefaultProduct();
		ProductEvent.Data data = new ProductEvent.Data();
		data.setProduct(product);
		ProductEvent productEvent = new ProductEvent();
		productEvent.setData(data);
		productEvent.setDatacontenttype(CONTENT_TYPE);
		productEvent.setId(ID);
		productEvent.setIdoc(IDOC);
		productEvent.setSource(SOURCE_PATH);
		productEvent.setSpecversion("1.0");
		productEvent.setSubject(GET_PRODUCT_PATH + product.getProductId());
		final Instant instant = Instant.parse("2021-01-08T19:32:41Z");
		productEvent.setTime(instant);
		productEvent.setType("enterpriseservices.product.all");
		return productEvent;
	}
}