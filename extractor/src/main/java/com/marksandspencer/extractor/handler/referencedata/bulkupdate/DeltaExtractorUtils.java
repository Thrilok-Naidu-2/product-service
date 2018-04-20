package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

public class DeltaExtractorUtils {

	public static <K, V> Map<K, V> itemsNotInOther(final Map<K, V> thisItems, final Map<K, V> otherItems) {
		Set<K> otherKeys = otherItems.keySet();
		return thisItems.entrySet().stream().filter(not(entry -> otherKeys.contains(entry.getKey()))).collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
	}

	public static <T> Predicate<T> not(Predicate<T> t) {
		return t.negate();
	}

	public static <K, V> Map<K, V> changedItems(final Map<K, V> currentItems, final Map<K, V> newItems) {
		Set<K> newKeys = newItems.keySet();
		Set<K> remainedKeys = currentItems.keySet().stream().filter(newKeys::contains).collect(toSet());
		return remainedKeys.stream().filter(key -> !nullSafeEquals(currentItems.get(key), newItems.get(key))).collect(toMap(Function.identity(), key -> newItems.get(key)));
	}

	public static <T> boolean nullSafeEquals(T thisItem, T otherItem) {
		return (thisItem == null && thisItem == null) || (thisItem != null && thisItem.equals(otherItem));
	}

	public static <T> List<T> listOf(List<T> list) {
		return Optional.of(list).orElse(emptyList());
	}

}
