package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.parser.I0016Parser;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;


import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Created by b8966378 on 16/03/2017.
 */
public class Listener {
    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductUpdateHandler productUpdateHandler;

    @Autowired
    private I0016Parser i0016Parser;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        final I0016Message i0016Message = (I0016Message) FileUtils.convertXmlStringToObject((String) record.value(), I0016Message.class);
        final List<Product> productList = i0016Parser.parse(i0016Message);
        for (Product product : productList) {
            final Product existingProduct = repository.findByArticleNo(product.getArticleNo());
            if (existingProduct != null) {
                productUpdateHandler.processMessage(product, existingProduct);
            } else {
                repository.save(product);
            }

        }
        latch.countDown();
    }

    public ProductRepository getRepository() {
        return repository;
    }

    public void setRepository(final ProductRepository repository) {
        this.repository = repository;
    }

    public ProductUpdateHandler getProductUpdateHandler() {
        return productUpdateHandler;
    }

    public void setProductUpdateHandler(final ProductUpdateHandler productUpdateHandler) {
        this.productUpdateHandler = productUpdateHandler;
    }

}
