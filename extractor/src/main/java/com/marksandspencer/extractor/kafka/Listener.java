package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.concurrent.CountDownLatch;

/**
 * Created by b8966378 on 16/03/2017.
 */
public class Listener {
    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductUpdateHandler productUpdateHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        final Product product = (Product) FileUtils.convertXmlToObject((String) record.value(), Product.class);
        final Product existingProduct = repository.findByArticleNo(product.getArticleNo());
        if (existingProduct != null) {
            productUpdateHandler.processMessage(product , existingProduct);
        } else {
            repository.save(product);
        }
        latch.countDown();
    }

    public Product buildLocaiton() {
        Product location = null ;
        try {

            final FileReader fileReader = new FileReader("/Users/c2072347/Reka/example1.xml");
            final BufferedReader br = new BufferedReader(fileReader);
            String currentLine;
            final StringBuilder builder = new StringBuilder();
            while ((currentLine = br.readLine()) != null) {
                builder.append(currentLine);
            }

            final String fileContent = builder.toString();
            location = (Product) FileUtils.convertXmlToObject(fileContent, Product.class);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return location;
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
