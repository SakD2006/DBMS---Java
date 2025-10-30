package com.example.library.dao;

import com.example.library.db.Database;
import com.example.library.model.Loan;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LoanDao {
    private final Database database;

    public LoanDao(Database database) {
        this.database = database;
    }

    public Loan create(Loan loan) throws SQLException {
        String sql = "INSERT INTO loans (book_id, member_id, loan_date, return_date) VALUES (?, ?, ?, NULL)";
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getMemberId());
            ps.setString(3, loan.getLoanDate().toString());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) loan.setId(rs.getInt(1));
            }
            return loan;
        }
    }

    public List<Loan> listActiveLoans() throws SQLException {
        String sql = "SELECT * FROM loans WHERE return_date IS NULL ORDER BY loan_date DESC";
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Loan> result = new ArrayList<>();
            while (rs.next()) result.add(map(rs));
            return result;
        }
    }

    public Loan findActiveByBookAndMember(int bookId, int memberId) throws SQLException {
        String sql = "SELECT * FROM loans WHERE book_id = ? AND member_id = ? AND return_date IS NULL";
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.setInt(2, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public void markReturned(int loanId, LocalDate returnDate) throws SQLException {
        String sql = "UPDATE loans SET return_date = ? WHERE id = ?";
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, returnDate.toString());
            ps.setInt(2, loanId);
            ps.executeUpdate();
        }
    }

    private Loan map(ResultSet rs) throws SQLException {
        String returnDateStr = rs.getString("return_date");
        LocalDate returnDate = returnDateStr == null ? null : LocalDate.parse(returnDateStr);
        return new Loan(
            rs.getInt("id"),
            rs.getInt("book_id"),
            rs.getInt("member_id"),
            LocalDate.parse(rs.getString("loan_date")),
            returnDate
        );
    }
}


