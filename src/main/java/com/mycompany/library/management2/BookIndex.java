package com.mycompany.library.management2;

import java.util.ArrayList;
import java.util.List;

public class BookIndex {

    private final CustomHashMap<String, List<Book>> index = new CustomHashMap<>();

    private String normalize(String title) {
        return title.trim().toLowerCase();
    }

    public void add(Book book) {
        String key = normalize(book.getTitle());
        List<Book> list = index.get(key);
        if (list == null) {
            list = new ArrayList<>();
            index.put(key, list);
        }
        list.add(book);
    }

    public List<Book> search(String title) {
        List<Book> list = index.get(normalize(title));
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }

    public void remove(Book book) {
        String key = normalize(book.getTitle());
        List<Book> list = index.get(key);
        if (list != null) {
            list.removeIf(b -> b.getId() == book.getId());
            if (list.isEmpty()) {
                index.remove(key);
            }
        }
    }

    // Búsqueda lineal de referencia, para comparar
    public static List<Book> linearSearch(List<Book> books, String title) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getTitle().equalsIgnoreCase(title.trim())) {
                result.add(b);
            }
        }
        return result;
    }
}
