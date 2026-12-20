package com.library.management.dto;

public class Recommendation {

    private final Long bookId;
    private final String title;
    private final String author;
    private final String category;
    private final boolean available;
    private final String reason;

    public Recommendation(Long bookId, String title, String author, String category,
                          boolean available, String reason) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.available = available;
        this.reason = reason;
    }

    public Long getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }
    public String getReason() { return reason; }
}
