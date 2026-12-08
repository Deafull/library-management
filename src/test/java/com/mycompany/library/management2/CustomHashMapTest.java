package com.mycompany.library.management2;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CustomHashMapTest {

    @Test
    void putAndGet() {
        CustomHashMap<String, Integer> map = new CustomHashMap<>();
        map.put("a", 1);
        assertEquals(1, map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    void missingKeyReturnsNull() {
        CustomHashMap<String, Integer> map = new CustomHashMap<>();
        assertNull(map.get("nope"));
        assertFalse(map.containsKey("nope"));
    }

    @Test
    void putSameKeyUpdatesValueWithoutGrowing() {
        CustomHashMap<String, Integer> map = new CustomHashMap<>();
        map.put("a", 1);
        map.put("a", 2);
        assertEquals(2, map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    void removeDeletesKey() {
        CustomHashMap<String, Integer> map = new CustomHashMap<>();
        map.put("a", 1);
        assertEquals(1, map.remove("a"));
        assertNull(map.get("a"));
        assertEquals(0, map.size());
    }

    @Test
    void survivesResizeWithManyEntries() {
        CustomHashMap<Integer, String> map = new CustomHashMap<>();
        for (int i = 0; i < 1000; i++) {
            map.put(i, "v" + i);
        }
        assertEquals(1000, map.size());
        for (int i = 0; i < 1000; i++) {
            assertEquals("v" + i, map.get(i));
        }
    }
}