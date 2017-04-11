package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.concurrent.CountDownLatch;

/**
 * Created by b8966378 on 16/03/2017.
 */
public class Listener {
    @Autowired
    private ProductRepository repository;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "topic1")
    public void listen(final ConsumerRecord<?, ?> record) {
        System.out.println("Found record");
        System.out.println((String) record.value());
        final Product product = (Product) FileUtils.convertXMLToObject((String) record.value(), Product.class);
        repository.save(product);
        latch.countDown();
    }

}
