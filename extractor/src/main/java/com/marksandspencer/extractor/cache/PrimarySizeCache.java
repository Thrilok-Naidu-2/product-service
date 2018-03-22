package com.marksandspencer.extractor.cache;


import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;
import static java.util.stream.Collectors.toList;

@Component
public class PrimarySizeCache implements ApplicationListener<ApplicationReadyEvent> {

    private final PrimarySizeRepository primarySizeRepository;

    private volatile Map<SizeKey, Size> sizeDetails;

    @Autowired
    public PrimarySizeCache(PrimarySizeRepository primarySizeRepository) {
        this.primarySizeRepository = primarySizeRepository;
    }


    public Size getSize(final SizeKey sizeKey ) {
        if (sizeDetails == null) {
            refresh();
        }

        Size size =  sizeDetails.get(sizeKey);

        return size;

    }

    public void refresh() {

        List<PrimarySizeCategory> primarySizeCategories = primarySizeRepository.findAll();

        List<SizeRange> ranges = primarySizeCategories.parallelStream().flatMap(this::getRanges).collect(toList());

        constructSizes(ranges);

    }

    private Stream<SizeRange> getRanges(final PrimarySizeCategory primarySizeCategory) {

        return primarySizeCategory.getRanges().stream();
    }

    private  synchronized  Map<SizeKey, Size> constructSizes(final List<SizeRange> ranges) {
        final Map<SizeKey, Size> sizeInfo = new HashMap<>();

        if (notEmptyCollection(ranges)) {
            ranges.forEach(range -> buildSize(range, range.getSizes(), sizeInfo));
        }

        sizeDetails = sizeInfo;

        return sizeDetails;
    }


    private void buildSize(final SizeRange range, final List<Size> sizes , final Map<SizeKey, Size> sizeInfo) {

        if(notEmptyCollection(sizes)) {
            sizes.forEach(size -> mapSizeKeyWithSize(range, size, sizeInfo));
        }

    }

    private void mapSizeKeyWithSize(final SizeRange range, final Size size, Map<SizeKey, Size> sizeInfo) {

        final List<SizeDescription> sizeDescriptions = size.getDescriptions();

        if(notEmptyCollection(sizeDescriptions)) {
            sizeDescriptions.forEach(sizeDesc -> sizeInfo.put(getSizeKey(range,sizeDesc), size ));
        }

    }


    private SizeKey getSizeKey(final SizeRange range, final SizeDescription sizeDesc) {
        return new SizeKey(range.getRangeCode(), sizeDesc.getId());
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }

}
