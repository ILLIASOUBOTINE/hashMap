package org.example.module1;

import java.util.Arrays;
import java.util.Objects;

public class HashMapCustomer<K,V> {
    private static final int INIT_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;

    private Node<K,V>[] table;
    private int counter;
    private int threshold;

    public HashMapCustomer() {
       this(INIT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    public HashMapCustomer(int capacity) {
        this.table = (Node<K, V>[]) new Node[tableSize(capacity)];
        this.threshold =(int)(capacity * LOAD_FACTOR);
    }

    public int size() {
        return counter;
    }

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
            // ключь совпадает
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

    public V get(K key) {
        Node<K,V> node = searchNode(key);
        return node == null ? null : node.value;
    }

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

    public void clear() {
        Arrays.fill(table,null);
        counter = 0;
    }

    public boolean containsKey(K key) {
        return searchNode(key) != null;
    }

    private int generateIndex(int hash) {
        return hash & (table.length - 1);
    }

    private int hash(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    // приводим всегда размер к степени двойки
    private int tableSize(int capacity) {
        int n = capacity - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return (n < 0) ? 1 : n + 1;
    }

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
