package com.mycompany.library.management2;

import java.util.ArrayList;
import java.util.List;

public class SearchBenchmark {

    public static void main(String[] args) {
        int n = 100_000;
        List<Book> books = new ArrayList<>();
        BookIndex index = new BookIndex();

        for (int i = 1; i <= n; i++) {
            Book b = new Book(i, "Book Title " + i, "Author " + (i % 100), true);
            books.add(b);
            index.add(b);
        }

        String target = "Book Title " + n; // el peor caso para la búsqueda lineal
        int searches = 200;

        long start = System.nanoTime();
        for (int i = 0; i < searches; i++) {
            BookIndex.linearSearch(books, target);
        }
        long linearUs = (System.nanoTime() - start) / 1_000;

        start = System.nanoTime();
        for (int i = 0; i < searches; i++) {
            index.search(target);
        }
        long hashUs = (System.nanoTime() - start) / 1_000;

        System.out.println("Libros: " + n + ", búsquedas: " + searches);
        System.out.println("Búsqueda lineal O(n):   " + linearUs + " µs");
        System.out.println("Hash map propio O(1):   " + hashUs + " µs");
    }
}