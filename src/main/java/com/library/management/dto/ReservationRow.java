package com.library.management.dto;

import java.time.LocalDate;

public class ReservationRow {

    private final Long id;
    private final String bookTitle;
    private final String memberName;
    private final LocalDate reservedDate;
    private final int position;
    private final boolean ready;

    public ReservationRow(Long id, String bookTitle, String memberName, LocalDate reservedDate,
                          int position, boolean ready) {
        this.id = id;
        this.bookTitle = bookTitle;
        this.memberName = memberName;
        this.reservedDate = reservedDate;
        this.position = position;
        this.ready = ready;
    }

    public Long getId() { return id; }
    public String getBookTitle() { return bookTitle; }
    public String getMemberName() { return memberName; }
    public LocalDate getReservedDate() { return reservedDate; }
    public int getPosition() { return position; }
    public boolean isReady() { return ready; }
}
