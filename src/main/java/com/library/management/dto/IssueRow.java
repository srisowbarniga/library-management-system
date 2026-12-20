package com.library.management.dto;

import java.time.LocalDate;

/** One row shown on Issue / Return / Reports / My Account pages. */
public class IssueRow {

    private final Long borrowId;
    private final Long bookId;
    private final String bookTitle;
    private final Long memberId;
    private final String memberName;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;
    private final long daysLate;
    private final double fine;
    private final boolean overdue;
    private final boolean returned;

    public IssueRow(Long borrowId, Long bookId, String bookTitle, Long memberId, String memberName,
                    LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
                    long daysLate, double fine, boolean overdue, boolean returned) {
        this.borrowId = borrowId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.memberId = memberId;
        this.memberName = memberName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.daysLate = daysLate;
        this.fine = fine;
        this.overdue = overdue;
        this.returned = returned;
    }

    public Long getBorrowId() { return borrowId; }
    public Long getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public Long getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public long getDaysLate() { return daysLate; }
    public double getFine() { return fine; }
    public boolean isOverdue() { return overdue; }
    public boolean isReturned() { return returned; }
}
