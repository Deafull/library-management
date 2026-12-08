package com.mycompany.library.management2;

/**
 * Hash map genérico con encadenamiento (separate chaining).
 * No admite claves null.
 */
public class CustomHashMap<K, V> {

    private static class Node<K, V> {
        final K key;
        V value;
        Node<K, V> next;

        Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private static final int INITIAL_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private Node<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        buckets = (Node<K, V>[]) new Node[INITIAL_CAPACITY];
    }

    private int indexFor(K key, int length) {
        int h = key.hashCode();
        h ^= (h >>> 16);                 // mezcla los bits para repartir mejor
        return (h & 0x7fffffff) % length; // evita índices negativos
    }

    public V get(K key) {
        Node<K, V> node = buckets[indexFor(key, buckets.length)];
        while (node != null) {
            if (node.key.equals(key)) {
                return node.value;
            }
            node = node.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        Node<K, V> node = buckets[indexFor(key, buckets.length)];
        while (node != null) {
            if (node.key.equals(key)) {
                return true;
            }
            node = node.next;
        }
        return false;
    }

    public void put(K key, V value) {
        int i = indexFor(key, buckets.length);
        for (Node<K, V> node = buckets[i]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                node.value = value;      // la clave ya existía: actualiza
                return;
            }
        }
        buckets[i] = new Node<>(key, value, buckets[i]); // inserta al inicio
        size++;
        if (size > buckets.length * LOAD_FACTOR) {
            resize();
        }
    }

    public V remove(K key) {
        int i = indexFor(key, buckets.length);
        Node<K, V> prev = null;
        Node<K, V> node = buckets[i];
        while (node != null) {
            if (node.key.equals(key)) {
                if (prev == null) {
                    buckets[i] = node.next;
                } else {
                    prev.next = node.next;
                }
                size--;
                return node.value;
            }
            prev = node;
            node = node.next;
        }
        return null;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] old = buckets;
        Node<K, V>[] bigger = (Node<K, V>[]) new Node[old.length * 2];
        for (Node<K, V> head : old) {
            Node<K, V> node = head;
            while (node != null) {
                Node<K, V> next = node.next;
                int i = indexFor(node.key, bigger.length);
                node.next = bigger[i];
                bigger[i] = node;
                node = next;
            }
        }
        buckets = bigger;
    }
}