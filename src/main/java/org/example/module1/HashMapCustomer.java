package org.example.module1;

import java.util.Arrays;
import java.util.Objects;

/**
 * Custom hash table based implementation of {@link MapCustom}.
 *
 * <p>This class provides a simplified analogue of a hash map using an array of buckets.
 * Each bucket contains a linked list (separate chaining) to resolve hash collisions.
 *
 * <p><b>Key features:</b>
 * <ul>
 *     <li>Uses hashing to distribute keys across buckets</li>
 *     <li>Handles collisions via singly linked list</li>
 *     <li>Automatically resizes when load factor threshold is exceeded</li>
 * </ul>
 *
 * <p><b>Performance characteristics:</b>
 * <ul>
 *     <li>Average case: O(1) for put, get, remove</li>
 *     <li>Worst case: O(n) when many collisions occur</li>
 * </ul>
 *
 * <p><b>Implementation details:</b>
 * <ul>
 *     <li>Initial capacity is {@value #INIT_CAPACITY}</li>
 *     <li>Load factor is {@value #LOAD_FACTOR}</li>
 *     <li>Table size is always a power of two</li>
 *     <li>Hash is spread using XOR to reduce collisions</li>
 * </ul>
 *
 * <p>This implementation is not thread-safe.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values
 */
public class HashMapCustomer<K,V> implements MapCustom<K,V> {
    private static final int INIT_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;

    private Node<K,V>[] table;
    private int counter;
    private int threshold;

    /**
     * Constructs a map with default initial capacity.
     */
    public HashMapCustomer() {
       this(INIT_CAPACITY);
    }

    /**
     * Constructs a map with specified initial capacity.
     *
     * @param capacity initial capacity of the hash table
     */
    @SuppressWarnings("unchecked")
    public HashMapCustomer(int capacity) {
        this.table = (Node<K, V>[]) new Node[tableSize(capacity)];
        this.threshold =(int)(table.length * LOAD_FACTOR);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return counter;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Inserts a key-value pair into the map. If the key already exists,
     * its value is replaced. Handles collisions using linked list chaining.
     */
    @Override
    public V put(K key, V value) {
        int hash = hash(key);
        int index = generateIndex(hash);

        Node<K,V> current = table[index];

        // бакет пустой
        if (current == null) {
            table[index] = new Node<>(key, value, hash);
            counter++;
            return null;
        }
        Node<K,V> prev = null;

        // бакет не пустой
        while (current != null) {
            // ключ совпадает
            if (current.hash == hash && (Objects.equals(current.key, key))) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }

            prev = current;
            current = current.next;
        }

        // нет совпадений
        prev.next = new Node<>(key, value, hash);
        counter++;

        // увеличение table
        if (counter >= threshold) {
            resize();
        }
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Retrieves value by key using hash lookup.
     */
    @Override
    public V get(K key) {
        Node<K,V> node = searchNode(key);
        return node == null ? null : node.value;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Removes the key-value pair from the map if present.
     */
    @Override
    public V remove(K key) {
        int hash = hash(key);
        int index = generateIndex(hash);

        Node<K,V> current = table[index];
        if (current == null) return null;

        Node<K,V> prev = null;
        while (current != null) {
            if (current.hash == hash && (Objects.equals(current.key, key))) {
               V value = current.value;
               if (prev == null) {
                   table[index] = current.next;
               } else {
                   prev.next = current.next;
               }
               current = null;
               counter--;
               return value;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Clears the entire map by removing all entries.
     */
    @Override
    public void clear() {
        Arrays.fill(table,null);
        counter = 0;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Checks if a key exists in the map.
     */
    @Override
    public boolean containsKey(K key) {
        return searchNode(key) != null;
    }

    /**
     * Generates index in table based on hash value.
     *
     * @param hash hash code of key
     * @return index within table bounds
     */
    private int generateIndex(int hash) {
        return hash & (table.length - 1);
    }

    /**
     * Computes hash for the given key.
     * Applies bit-mixing to reduce collisions.
     *
     * @param key key object
     * @return processed hash value
     */
    private int hash(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    /**
     * Calculates nearest power of two for table size.
     *
     * @param capacity requested capacity
     * @return adjusted capacity (power of two)
     */
    private int tableSize(int capacity) {
        int n = capacity - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return (n < 0) ? 1 : n + 1;
    }

    /**
     * Searches for a node by key in the table.
     *
     * @param key key to search
     * @return node if found, otherwise null
     */
    private Node<K,V> searchNode(K key) {
        int hash = hash(key);
        Node<K,V> current = table[generateIndex(hash)];

        while (current != null) {
            if (current.hash == hash && (Objects.equals(current.key, key))) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Resizes the hash table when load factor threshold is exceeded.
     * Doubles capacity and redistributes existing entries.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K,V>[] oldTable = table;
        int oldCapacity = oldTable.length;
        int newCapacity = oldCapacity * 2;

        threshold = (int)(newCapacity * LOAD_FACTOR);

        Node<K,V>[] newTable = (Node<K,V>[]) new Node[newCapacity];

        for (int i = 0; i < oldCapacity; i++) {
            Node<K, V> current = oldTable[i];

            if (current == null) continue;

            Node<K, V> leftHead = null, leftTail = null;
            Node<K, V> rightHead = null, rightTail = null;

            while (current != null) {
                Node<K, V> next = current.next;

                if ((current.hash & oldCapacity) == 0) {
                    if (leftHead == null) {
                        leftHead = current;
                    } else {
                        leftTail.next = current;
                    }
                    leftTail = current;
                } else {
                    if (rightHead == null) {
                        rightHead = current;
                    } else {
                        rightTail.next = current;
                    }
                    rightTail = current;
                }

                current = next;
            }

            if (leftTail != null) {
                leftTail.next = null;
                newTable[i] = leftHead;
            }

            if (rightTail != null) {
                rightTail.next = null;
                newTable[i + oldCapacity] = rightHead;
            }
        }
        table = newTable;
    }

    /**
     * Node representing a key-value pair stored in the hash table.
     * Used as an element of a singly linked list within a bucket.
     */
    static public class Node<K,V> {
        private final int hash;
        private final K key;
        private V value;
        private Node<K,V> next;

        Node(K key, V value, int hash) {
            this.key = key;
            this.value = value;
            this.hash = hash;
        }
    }

}
