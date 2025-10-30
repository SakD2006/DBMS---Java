package com.example.library.model;

import java.time.LocalDate;

public class Loan {
    private Integer id;
    private int bookId;
    private int memberId;
    private LocalDate loanDate;
    private LocalDate returnDate; // nullable

    public Loan(Integer id, int bookId, int memberId, LocalDate loanDate, LocalDate returnDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.loanDate = loanDate;
        this.returnDate = returnDate;
    }

    public Loan(int bookId, int memberId, LocalDate loanDate) {
        this(null, bookId, memberId, loanDate, null);
    }

    public Integer getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public void setId(Integer id) { this.id = id; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    @Override
    public String toString() {
        return "Loan{" +
            "id=" + id +
            ", bookId=" + bookId +
            ", memberId=" + memberId +
            ", loanDate=" + loanDate +
            ", returnDate=" + returnDate +
            '}';
    }
}


