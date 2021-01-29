package com.marksandspencer.extractor.factory;


import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.marksandspencer.extractor.domain.ProductPack;
import com.marksandspencer.extractor.domain.event.Product;
import com.marksandspencer.extractor.domain.event.ProductEvent;
import com.marksandspencer.extractor.domain.kafka.EventOutput;
import com.marksandspencer.extractor.factory.PackFactory;

import java.time.Instant;

public class ProductEventFactory {

	private static final String SOURCE_PATH = "/api/products/v1";

	private static final String GET_PACK_PATH = "/api/products/v1/id/";
	private static final String CONTENT_TYPE = "application/json";

	private static final String IDOC = "0000001973169098";

	private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

	public static ProductEvent buildProductEvent() {

		Product product = ProductFactory.getProduct();
		ProductEvent productEvent = new ProductEvent();
		productEvent.setData(productPack);
		eventOutput.setDataContentType(CONTENT_TYPE);
		eventOutput.setId(ID);
		eventOutput.setIdoc(IDOC);
		eventOutput.setSource(SOURCE_PATH);
		eventOutput.setSpecVersion("1.0");
		eventOutput.setSubject(GET_PACK_PATH + productPack.getPackID());
		final Instant instant = Instant.parse("2021-01-08T19:32:41Z");
		eventOutput.setTime(instant);
		eventOutput.setType("enterpriseservices.productpack.all");
		return eventOutput;
	}