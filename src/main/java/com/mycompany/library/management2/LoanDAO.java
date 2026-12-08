package com.mycompany.library.management2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    public int insert(Connection conn, int bookId, int memberId, String loanDate) throws SQLException {
        String sql = "INSERT INTO loans (book_id, member_id, loan_date) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bookId);
            ps.setInt(2, memberId);
            ps.setString(3, loanDate);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public int countActiveByMember(Connection conn, int memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loans WHERE member_id = ? AND return_date IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Devuelve el id del libro de un préstamo activo, o -1 si no existe o ya fue devuelto
    public int findActiveBookId(Connection conn, int loanId) throws SQLException {
        String sql = "SELECT book_id FROM loans WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public void markReturned(Connection conn, int loanId, String returnDate) throws SQLException {
        String sql = "UPDATE loans SET return_date = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, returnDate);
            ps.setInt(2, loanId);
            ps.executeUpdate();
        }
    }

    // Solo cambia si el libro existe Y estaba disponible. true = lo reservó.
    public boolean markBookUnavailable(Connection conn, int bookId) throws SQLException {
        String sql = "UPDATE books SET available = 0 WHERE id = ? AND available = 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    public void markBookAvailable(Connection conn, int bookId) throws SQLException {
        String sql = "UPDATE books SET available = 1 WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.executeUpdate();
        }
    }

    public List<Loan> findActiveByMember(int memberId) throws SQLException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT id, book_id, member_id, loan_date, return_date "
                   + "FROM loans WHERE member_id = ? AND return_date IS NULL ORDER BY id";
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(new Loan(rs.getInt("id"), rs.getInt("book_id"),
                            rs.getInt("member_id"), rs.getString("loan_date"),
                            rs.getString("return_date")));
                }
            }
        }
        return loans;
    }
}