package com.mycompany.library.management2;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LibraryServiceTest {

    @TempDir
    Path tempDir;

    private BookDAO bookDao;
    private MemberDAO memberDao;
    private LibraryService service;

    @BeforeEach
    void setUp() throws Exception {
        Database.setUrl("jdbc:sqlite:" + tempDir.resolve("test.db"));
        Database.init();
        bookDao = new BookDAO();
        memberDao = new MemberDAO();
        service = new LibraryService();
    }

    @AfterEach
    void tearDown() {
        Database.resetUrl();
    }

    private int newBook(String title) throws Exception {
        return bookDao.add(new Book(title, "Some Author"));
    }

    private int newMember(String email) throws Exception {
        return memberDao.add(new Member("Test Member", email));
    }

    @Test
    void borrowingMarksBookAsUnavailable() throws Exception {
        int book = newBook("Clean Code");
        int member = newMember("a@test.com");

        service.borrowBook(book, member);

        assertFalse(bookDao.findById(book).isAvailable());
    }

    @Test
    void borrowingAnAlreadyBorrowedBookFails() throws Exception {
        int book = newBook("Clean Code");
        int member = newMember("a@test.com");
        service.borrowBook(book, member);

        assertThrows(LibraryException.class, () -> service.borrowBook(book, member));
    }

    @Test
    void returningMakesBookAvailableAgain() throws Exception {
        int book = newBook("Clean Code");
        int member = newMember("a@test.com");
        int loan = service.borrowBook(book, member);

        service.returnBook(loan);

        assertTrue(bookDao.findById(book).isAvailable());
    }

    @Test
    void returningTwiceFails() throws Exception {
        int book = newBook("Clean Code");
        int member = newMember("a@test.com");
        int loan = service.borrowBook(book, member);
        service.returnBook(loan);

        assertThrows(LibraryException.class, () -> service.returnBook(loan));
    }

    @Test
    void memberCannotExceedMaxActiveLoans() throws Exception {
        int member = newMember("a@test.com");
        for (int i = 0; i < LibraryService.MAX_ACTIVE_LOANS; i++) {
            service.borrowBook(newBook("Book " + i), member);
        }
        int extra = newBook("One too many");

        assertThrows(LibraryException.class, () -> service.borrowBook(extra, member));
        assertTrue(bookDao.findById(extra).isAvailable()); // el rollback no dejó el libro bloqueado
    }

    @Test
    void borrowingWithUnknownMemberFails() throws Exception {
        int book = newBook("Clean Code");

        assertThrows(LibraryException.class, () -> service.borrowBook(book, 999));
    }
}