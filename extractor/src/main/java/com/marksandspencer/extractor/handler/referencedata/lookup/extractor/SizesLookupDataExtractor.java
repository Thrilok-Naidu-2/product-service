package com.marksandspencer.extractor.handler.referencedata.lookup.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BinaryOperator;

import static com.google.common.collect.Lists.newArrayList;
import static com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants.LANGUAGE_EN;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.listOf;
import static com.marksandspencer.extractor.utils.ReferenceDataUtils.as2PaddedIntegerString;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Component
public class SizesLookupDataExtractor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public <T extends SizeCategory> Map<SizeLookupKey, Size> extractLookupData(final List<T> currentReferenceData) {

        Map<String, Map<SizeLookupKey, Size>> sizesPerCategory = new HashMap<>();

        listOf(currentReferenceData).stream().filter(this::validCategoryName).forEach(category -> sizesPerCategory.put(category.getCategoryName(), getSizesForCategory(category)));

        Map<SizeLookupKey, Size> allSizes = mergeSizesFromCategories(sizesPerCategory);

        return allSizes;
    }

    private boolean validCategoryName(SizeCategory category) {
        if (isBlank(category.getCategoryName())) {
            //In this case the data is corrupt and the algorithm likely will not work as expected so need to alert.
            logger.info("Blank category name '" + category.getCategoryName() + "' with category ID: '" + category.getCategoryId() + "' and descriptions: '" + category.getCategoryDescriptions() + "'.");
        }

        //But if there is only one of these errors the algorithm may be able to recover from it so let it continue.
        return true;
    }

    private <T extends SizeCategory> Map<SizeLookupKey, Size> getSizesForCategory(T category) {

        Map<SizeLookupKey, Size> sizesForCategory = new HashMap<>();

        listOf(category.getRanges()).stream().filter(this::validRangeCode).forEach(range -> sizesForCategory.putAll(getSizesForRange(range)));

        return sizesForCategory;
    }

    /**
     * We cannot create size key without range code so we filter out those ranges.
     */
    private boolean validRangeCode(SizeRange range) {
        if (isBlank(range.getRangeCode())) {
            logger.info("Blank range code with range ID: '" + range.getRangeId() + "'.");
            return false;
        }

        return true;
    }

    private Map<SizeLookupKey, Size> getSizesForRange(SizeRange range) {
        String rangeCode = range.getRangeCode();

        Map<SizeLookupKey, List<Size>> allSizes = listOf(range.getSizes()).stream()
                .filter(this::hasIndex)
                .map(this::sizeWithEnglishDescriptionOnly)
                .collect(toMap((size) -> createKey(rangeCode, size.getIndex()), (size) -> newArrayList(size), collectValuesForSameIndex()));

        Map<SizeLookupKey, Size> sizesWithUniqueIndex = allSizes.entrySet().stream()
                .filter(this::sizeWithUniqueIndexWithinRange)
                .map(this::toSingleSizeEntry)
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));

        return sizesWithUniqueIndex;
    }

    /**
     * We cannot create size key without index so we filter out those sizes.
     */
    private boolean hasIndex(Size size) {
        String index = size.getIndex();
        if (isBlank(index)) {
            logger.info("Blank size index for size: " + size);
            return false;
        }

        return true;
    }

    private Size sizeWithEnglishDescriptionOnly(Size originalSize) {

        List<SizeDescription> englishDescriptions = listOf(originalSize.getDescriptions()).stream().filter(this::isEnglish).collect(toList());

        if (englishDescriptions.size() < 1) {
            logger.info("No English description was found for size: " + originalSize);
        }

        if (englishDescriptions.size() > 1) {
            logger.info("More than one English description was found for size: " + originalSize);
        }

        return new Size(originalSize.getIndex(), originalSize.getPosition(), englishDescriptions);
    }

    private <T extends List<Size>> BinaryOperator<T> collectValuesForSameIndex() {
        return (s, a) -> {
            s.addAll(a);
            return s;
        };
    }

    private boolean sizeWithUniqueIndexWithinRange(Map.Entry<SizeLookupKey, List<Size>> sizesForSameIndex) {
        SizeLookupKey key = sizesForSameIndex.getKey();
        List<Size> sizes = sizesForSameIndex.getValue();

        if (sizes.size() > 1) {
            logger.info("Multiple sizes were found for the same key within the same category. Key: " + key + ", Sizes: [" + sizes + "]");
            return false;
        }

        if (sizes.size() < 1) {
            logger.info("No size for key: [" + key + "]");
            return false;
        }

        return true;
    }

    private Map.Entry<SizeLookupKey, Size> toSingleSizeEntry(Map.Entry<SizeLookupKey, List<Size>> sizesForSameIndex) {
        return new AbstractMap.SimpleEntry<>(sizesForSameIndex.getKey(), sizesForSameIndex.getValue().get(0));
    }

    /**
     * At the moment we set the EN description to the product only so this is also what we extract only to avoid bulk update if irrelevant description is changing.
     */
    private boolean isEnglish(SizeDescription description) {
        return LANGUAGE_EN.equalsIgnoreCase(description.getLanguage());
    }

    private SizeLookupKey createKey(String rangeCode, String sizeIndex) {
        return new SizeLookupKey(rangeCode, as2PaddedIntegerString(sizeIndex));
    }

    private Map<SizeLookupKey, Size> mergeSizesFromCategories(final Map<String, Map<SizeLookupKey, Size>> sizesPerCategory) {

        Map<SizeLookupKey, List<SizeWithCategory>> allSizesForAllCategories = new HashMap<>();

        sizesPerCategory.entrySet().forEach(sizePerCategory -> mergeSizesPerCategory(allSizesForAllCategories, sizePerCategory.getKey(), sizePerCategory.getValue()));

        Map<SizeLookupKey, Size> allSizes = allSizesForAllCategories.entrySet().stream().filter(this::noDuplicateSize).map(this::toSingleSizePerKey).filter(Objects::nonNull).collect(toMap(Map.Entry::getKey, Map.Entry::getValue));

        return allSizes;
    }

    private void mergeSizesPerCategory(Map<SizeLookupKey, List<SizeWithCategory>> allSizes, String category, Map<SizeLookupKey, Size> sizesForCategory) {

        if (sizesForCategory == null) {
            logger.info("No sizes were found for category: " + category);
            return;
        }

        sizesForCategory.entrySet().forEach(sizeForCategory -> addSize(allSizes, category, sizeForCategory.getKey(), sizeForCategory.getValue()));
    }

    private void addSize(Map<SizeLookupKey, List<SizeWithCategory>> allSizes, String category, SizeLookupKey key, Size size) {

        if (!allSizes.containsKey(key)) {
            allSizes.put(key, new ArrayList<>(1));
        }

        List<SizeWithCategory> sizesWithCategory = allSizes.get(key);

        sizesWithCategory.add(new SizeWithCategory(category, size));
    }

    /**
     * The service design assumed that the range codes are unique globally but turned out that they can technically be the same under
     * different category. The decision was made (by the business stake holders) that in the current solution we exclude these
     * items (to avoid ambiguity) and log an error to be able to detect these cases and do the right action to correct it.
     * (We do not expect that this ever happen, but need to report if happens.)
     */
    private boolean noDuplicateSize(Map.Entry<SizeLookupKey, List<SizeWithCategory>> sizesPerKey) {

        List<SizeWithCategory> sizesWithCategory = sizesPerKey.getValue();

        if (sizesWithCategory.size() > 1) {
            for (SizeWithCategory sizeWithCategory : sizesWithCategory) {
                logger.info("Multiple sizes were found for the same key. Key:  " + sizesPerKey.getKey() + ", Category: " + sizeWithCategory.getCategory() + ", size: " + sizeWithCategory.getSize());
            }
            return false;
        } else {
            return true;
        }
    }

    private Map.Entry<SizeLookupKey, Size> toSingleSizePerKey(Map.Entry<SizeLookupKey, List<SizeWithCategory>> sizeWithCategory) {
        SizeLookupKey key = sizeWithCategory.getKey();
        List<SizeWithCategory> values = sizeWithCategory.getValue();

        if (values.size() < 1) {
            logger.error("No size was found for key: " + key);
            return null;
        }

        return new AbstractMap.SimpleEntry<>(key, values.get(0).getSize());
    }

    private static class SizeWithCategory {

        private final String category;

        private final Size size;

        public SizeWithCategory(final String category, final Size size) {
            this.category = category;
            this.size = size;
        }

        public String getCategory() {
            return category;
        }

        public Size getSize() {
            return size;
        }
    }

}
