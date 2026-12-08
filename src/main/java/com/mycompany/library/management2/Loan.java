package com.mycompany.library.management2;

public class Loan {

    private final int id;
    private final int bookId;
    private final int memberId;
    private final String loanDate;
    private final String returnDate; // null si sigue prestado

    public Loan(int id, int bookId, int memberId, String loanDate, String returnDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.loanDate = loanDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public String getLoanDate() { return loanDate; }
    public String getReturnDate() { return returnDate; }
    public boolean isActive() { return returnDate == null; }

    @Override
    public String toString() {
        return "Loan[" + id + "] book=" + bookId + " member=" + memberId
                + " from " + loanDate + (isActive() ? " (active)" : " to " + returnDate);
    }
}