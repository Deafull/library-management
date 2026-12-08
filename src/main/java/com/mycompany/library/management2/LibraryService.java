package com.mycompany.library.management2;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class LibraryService {

    public static final int MAX_ACTIVE_LOANS = 3;

    private final MemberDAO memberDao = new MemberDAO();
    private final LoanDAO loanDao = new LoanDAO();

    public int borrowBook(int bookId, int memberId) throws LibraryException, SQLException {
        if (memberDao.findById(memberId) == null) {
            throw new LibraryException("Member " + memberId + " does not exist");
        }

        try (Connection conn = Database.connect()) {
            conn.setAutoCommit(false); // inicia la transacción
            try {
                if (loanDao.countActiveByMember(conn, memberId) >= MAX_ACTIVE_LOANS) {
                    throw new LibraryException("Member " + memberId
                            + " already has " + MAX_ACTIVE_LOANS + " active loans");
                }
                if (!loanDao.markBookUnavailable(conn, bookId)) {
                    throw new LibraryException("Book " + bookId + " does not exist or is not available");
                }
                int loanId = loanDao.insert(conn, bookId, memberId, LocalDate.now().toString());
                conn.commit();
                return loanId;
            } catch (LibraryException | SQLException e) {
                conn.rollback(); // si algo falla, no queda nada a medias
                throw e;
            }
        }
    }

    public void returnBook(int loanId) throws LibraryException, SQLException {
        try (Connection conn = Database.connect()) {
            conn.setAutoCommit(false);
            try {
                int bookId = loanDao.findActiveBookId(conn, loanId);
                if (bookId == -1) {
                    throw new LibraryException("Loan " + loanId + " does not exist or was already returned");
                }
                loanDao.markReturned(conn, loanId, LocalDate.now().toString());
                loanDao.markBookAvailable(conn, bookId);
                conn.commit();
            } catch (LibraryException | SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
