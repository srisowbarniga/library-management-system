package com.library.management.dto;

import java.time.LocalDate;

/** One line in the "Recent activity" list on the admin dashboard. */
public class ActivityRow {

    private final String label;
    private final String badgeClass;
    private final String text;
    private final String when;
    private final LocalDate date;
    private final long sortKey;

    public ActivityRow(String label, String badgeClass, String text, String when,
                       LocalDate date, long sortKey) {
        this.label = label;
        this.badgeClass = badgeClass;
        this.text = text;
        this.when = when;
        this.date = date;
        this.sortKey = sortKey;
    }

    public String getLabel() { return label; }
    public String getBadgeClass() { return badgeClass; }
    public String getText() { return text; }
    public String getWhen() { return when; }
    public LocalDate getDate() { return date; }
    public long getSortKey() { return sortKey; }
}
