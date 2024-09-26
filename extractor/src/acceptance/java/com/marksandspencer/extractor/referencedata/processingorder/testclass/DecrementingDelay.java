package com.marksandspencer.extractor.referencedata.processingorder.testclass;

import java.util.concurrent.atomic.AtomicInteger;

public class DecrementingDelay {

    private final AtomicInteger delayInMs;

    private final int delayReduceAmount;

    public DecrementingDelay(final int initialDelayInMs, final int delayReduceAmount) {
        this.delayInMs = new AtomicInteger(initialDelayInMs);
        this.delayReduceAmount = delayReduceAmount;
    }

    public long getDelayInMs() {
        long delay = delayInMs.getAndAdd(-1 * delayReduceAmount);
        return delay > 0 ? delay : 0;
    }
}
