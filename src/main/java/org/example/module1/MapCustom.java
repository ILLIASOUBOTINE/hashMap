package org.example.module1;


/**
 * Custom Map interface representing a simplified key-value storage.
 * <p>
 * Provides basic operations for storing, retrieving and removing elements.
 *
 * @param <K> type of keys maintained by this map
 * @param <V> type of mapped values
 */
public interface MapCustom<K,V> {

    /**
     * Returns the number of key-value pairs in the map.
     *
     * @return current size of the map
     */
    int size();

    /**
     * Associates the specified value with the specified key.
     * If the key already exists, the old value is replaced.
     *
     * @param key key with which the value is associated
     * @param value value to be stored
     * @return previous value associated with key, or null if none
     */
    V put(K key, V value);

    /**
     * Returns the value associated with the specified key.
     *
     * @param key key whose value is to be returned
     * @return value or null if key does not exist
     */
    V get(K key);

    /**
     * Removes the mapping for a key if it exists.
     *
     * @param key key whose mapping is to be removed
     * @return removed value or null if key not found
     */
    V remove(K key);

    /**
     * Removes all key-value pairs from the map.
     */
    void clear();

    /**
     * Checks whether the map contains the specified key.
     *
     * @param key key to check
     * @return true if key exists, false otherwise
     */
    boolean containsKey(K key);
}
