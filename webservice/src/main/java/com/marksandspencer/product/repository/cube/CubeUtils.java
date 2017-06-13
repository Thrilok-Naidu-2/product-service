package com.marksandspencer.product.repository.cube;

import com.microsoft.azure.documentdb.Database;
import com.microsoft.azure.documentdb.DocumentClient;
import com.microsoft.azure.documentdb.DocumentClientException;
import com.microsoft.azure.documentdb.DocumentCollection;
import com.microsoft.azure.documentdb.StoredProcedure;
import com.microsoft.azure.documentdb.StoredProcedureResponse;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility methods to build a query using documentdb-lumenize.
 */
public class CubeUtils {

    private static final String DATABASE_NAME = "regDB";

    private static final String COLLECTION_NAME = "Product";

    private static final String SEARCH_QUERY = "SELECT * FROM root r WHERE r.id='%s'";

    private static final String CUBE_DIMENSIONS = "dimensions";

    private static final String CUBE_METRICS = "metrics";

    private static final String CUBE_CONFIG = "cubeConfig";

    private static final String CUBE_FILTER_QUERY = "filterQuery";

    private static final String CUBE_FIELD = "field";

    private static final String CUBE_FUNCTION = "f";

    private static final String CUBE_FUNCTION_UNIQUE_VALUES = "uniqueValues";

    private static Database getDatabase(final DocumentClient documentClient) {
        return documentClient.queryDatabases(
                String.format(SEARCH_QUERY, DATABASE_NAME), null)
                .getQueryIterable().toList().get(0);
    }

    public static DocumentCollection getCollection(final DocumentClient documentClient) {
        final Database database = getDatabase(documentClient);
        return documentClient
                .queryCollections(database.getSelfLink(), String.format(SEARCH_QUERY, COLLECTION_NAME), null)
                .getQueryIterable().toList().get(0);
    }

    public static StoredProcedure getStoredProcedure(final DocumentClient documentClient, final String id) {
        final DocumentCollection collection = getCollection(documentClient);
        return documentClient.queryStoredProcedures(collection.getSelfLink(), String.format(SEARCH_QUERY, id), null)
                .getQueryIterable().toList().get(0);
    }

    /**
     * Get the dimensions of the query, ie. the groups we'll be grouping by
     */
    public static List<Map<String, Object>> getDimensions(final String... groups) {
        return Arrays.stream(groups).filter(group -> group != null).map(group -> getDimension(group)).collect(Collectors.toList());
    }

    private static Map<String, Object> getDimension(final String group) {
        final Map<String, Object> dimension = new HashMap<>();
        dimension.put(CUBE_FIELD, group);
        return dimension;
    }

    /**
     * Get the metrics of the query, ie. the attributes we'll want to return
     */
    public static List<Map<String, Object>> getMetrics(final String... fields) {
        return Arrays.stream(fields).map(field -> getMetric(field)).collect(Collectors.toList());
    }

    private static Map<String, Object> getMetric(final String field) {
        final Map<String, Object> metric = new HashMap<>();
        metric.put(CUBE_FIELD, field);
        metric.put(CUBE_FUNCTION, CUBE_FUNCTION_UNIQUE_VALUES);
        return metric;
    }

    public static String getFilterQuery(final String searchAttribute, final List<String> searchValues, final String filterAttribute, final String filterValue) {
        String query = String.format("SELECT * FROM Product p WHERE p.%s IN ('" + StringUtils.join(searchValues, "','") + "')", searchAttribute);
        if (!filterValue.isEmpty()) {
            query += String.format(" AND p.%s='%s'", filterAttribute, filterValue);
        }
        return query;
    }

    /**
     * Wrap up all the configuration we're sending to the stored procedure so that it can be
     * interpreted.
     * @param dimensions The groups to group returned attributes by
     * @param metrics The attributes to return
     * @param filterQuery Filters against the returned attributes
     * @return The wrapped configuration for the stored procedure
     */
    private static Map<String, Object> getStoredProcedureConfig(final List<?> dimensions, final List<?> metrics, final String filterQuery) {
        final Map<String, Object> config = new HashMap<>();

        config.put(CUBE_DIMENSIONS, dimensions);
        config.put(CUBE_METRICS, metrics);

        final Map<String, Object> configWrapper = new HashMap<>();
        configWrapper.put(CUBE_CONFIG, config);
        configWrapper.put(CUBE_FILTER_QUERY, filterQuery);

        return configWrapper;
    }

    public static JSONObject executeStoredProcedure(final DocumentClient documentClient, final String id, final List<?> dimensions, final List<?> metrics, final String filterQuery) throws DocumentClientException {
        final StoredProcedure storedProcedure = getStoredProcedure(documentClient, id);
        final Map<String, Object> config = getStoredProcedureConfig(dimensions, metrics, filterQuery);
        final Object[] wrappedConfig = new Object[]{config};

        final StoredProcedureResponse response = documentClient.executeStoredProcedure(storedProcedure.getSelfLink(), wrappedConfig);
        return new JSONObject(response.getResponseAsString());
    }
}
