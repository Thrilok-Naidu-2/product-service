package com.marksandspencer.extractor.domain.referencedata.delta;

public class DeltaWithStats<T extends ReferenceDataDelta> {

    private final int origCount;

    private final int newCount;

    private final T delta;

    public DeltaWithStats(final int origCount, final int newCount, final T delta) {
        this.origCount = origCount;
        this.newCount = newCount;
        this.delta = delta;
    }

    public int getOrigCount() {
        return origCount;
    }

    public int getNewCount() {
        return newCount;
    }

    public T getDelta() {
        return delta;
    }
}