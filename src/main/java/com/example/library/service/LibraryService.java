package com.example.library.service;

import com.example.library.dao.BookDao;
import com.example.library.dao.LoanDao;
import com.example.library.dao.MemberDao;
import com.example.library.db.Database;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LibraryService {
    private final Database database;
    private final BookDao bookDao;
    private final MemberDao memberDao;
    private final LoanDao loanDao;

    public LibraryService(Database database) {
        this.database = database;
        this.bookDao = new BookDao(database);
        this.memberDao = new MemberDao(database);
        this.loanDao = new LoanDao(database);
    }

    public Book addBook(String title, String author, String isbn, int copies) throws SQLException {
        return bookDao.create(new Book(title, author, isbn, copies));
    }

    public Member addMember(String name, String email) throws SQLException {
        return memberDao.create(new Member(name, email));
    }

    public List<Book> listBooks() throws SQLException { return bookDao.listAll(); }
    public List<Member> listMembers() throws SQLException { return memberDao.listAll(); }

    public List<Book> searchBooks(String query) throws SQLException { return bookDao.search(query); }

    public Loan borrowBook(int bookId, int memberId) throws SQLException {
        try (Connection conn = database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Book book = bookDao.findById(bookId);
                if (book == null) throw new IllegalArgumentException("Book not found");
                if (book.getAvailableCopies() <= 0) throw new IllegalStateException("No copies available");
                Member member = memberDao.findById(memberId);
                if (member == null) throw new IllegalArgumentException("Member not found");

                try (PreparedStatement lock = conn.prepareStatement("SELECT available_copies FROM books WHERE id = ?")) {
                    lock.setInt(1, bookId);
                    lock.executeQuery();
                }

                bookDao.decrementAvailable(bookId);
                Loan loan = loanDao.create(new Loan(bookId, memberId, LocalDate.now()));
                conn.commit();
                return loan;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException) throw (SQLException) e;
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void returnBook(int bookId, int memberId) throws SQLException {
        try (Connection conn = database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Loan active = loanDao.findActiveByBookAndMember(bookId, memberId);
                if (active == null) throw new IllegalArgumentException("Active loan not found for this book and member");
                loanDao.markReturned(active.getId(), LocalDate.now());
                bookDao.incrementAvailable(bookId);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException) throw (SQLException) e;
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteBook(int id) throws SQLException { bookDao.delete(id); }
    public void deleteMember(int id) throws SQLException { memberDao.delete(id); }
    public List<Loan> listActiveLoans() throws SQLException { return loanDao.listActiveLoans(); }
}


