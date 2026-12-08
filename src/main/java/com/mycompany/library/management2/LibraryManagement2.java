package com.mycompany.library.management2;

public class LibraryManagement2 {

    public static void main(String[] args) {
        try {
            Database.init();
            BookDAO dao = new BookDAO();

            int id = dao.add(new Book("Clean Code", "Robert C. Martin"));
            dao.add(new Book("Introduction to Algorithms", "Cormen et al."));

            System.out.println("Todos los libros:");
            dao.findAll().forEach(System.out::println);

            Book b = dao.findById(id);
            b.setTitle("Clean Code (2nd copy)");
            dao.update(b);
            System.out.println("Actualizado: " + dao.findById(id));

            dao.delete(id);
            System.out.println("Después de borrar:");
            dao.findAll().forEach(System.out::println);
            MemberDAO memberDao = new MemberDAO();
memberDao.add(new Member("Ana Pérez", "ana@example.com"));
System.out.println("Socios:");
memberDao.findAll().forEach(System.out::println);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}