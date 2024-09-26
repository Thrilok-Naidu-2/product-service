package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toSet;

public class DeltaExtractorUtils {

    public static <K, V> Map<K, V> itemsNotInOther(final Map<K, V> thisItems, final Map<K, V> otherItems) {
        Set<K> otherKeys = otherItems.keySet();
        //The strange collect() is needed to be able to handle null values
        return thisItems.entrySet().stream().filter(not(entry -> otherKeys.contains(entry.getKey()))).collect(HashMap::new, (m, v) -> m.put(v.getKey(), v.getValue()), HashMap::putAll);
    }

    public static <T> Predicate<T> not(Predicate<T> predicate) {
        return predicate.negate();
    }

    public static <K, V> Map<K, V> changedItems(final Map<K, V> currentItems, final Map<K, V> newItems) {
        Set<K> newKeys = newItems.keySet();
        Set<K> remainedKeys = currentItems.keySet().stream().filter(newKeys::contains).collect(toSet());
        //The strange collect() is needed to be able to handle null values
        return remainedKeys.stream().filter(key -> !nullSafeEquals(currentItems.get(key), newItems.get(key))).collect(HashMap::new, (m, v) -> m.put(v, newItems.get(v)), HashMap::putAll);
    }

    public static <T> boolean nullSafeEquals(T thisItem, T otherItem) {
        return (thisItem == null && otherItem == null) || (thisItem != null && thisItem.equals(otherItem));
    }

    public static <T> List<T> listOf(List<T> list) {
        return Optional.ofNullable(list).orElse(emptyList());
    }

}
