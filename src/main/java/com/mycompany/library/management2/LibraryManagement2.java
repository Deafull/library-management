package com.mycompany.library.management2;

public class LibraryManagement2 {

    public static void main(String[] args) {
        try {
            Database.init();
            BookDAO bookDao = new BookDAO();
            MemberDAO memberDao = new MemberDAO();
            LibraryService service = new LibraryService();

            int b1 = bookDao.add(new Book("Clean Code", "Robert C. Martin"));
            int b2 = bookDao.add(new Book("Introduction to Algorithms", "Cormen et al."));
            int m1 = memberDao.add(new Member("Ana Pérez", "ana" + System.currentTimeMillis() + "@example.com"));

            int loanId = service.borrowBook(b1, m1);
            System.out.println("Préstamo creado: " + loanId);
            System.out.println("Libro después de prestar: " + bookDao.findById(b1));

            try {
                service.borrowBook(b1, m1); // el libro ya está prestado
            } catch (LibraryException e) {
                System.out.println("Error esperado: " + e.getMessage());
            }

            service.returnBook(loanId);
            System.out.println("Libro después de devolver: " + bookDao.findById(b1));

            try {
                service.returnBook(loanId); // ya fue devuelto
            } catch (LibraryException e) {
                System.out.println("Error esperado: " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}