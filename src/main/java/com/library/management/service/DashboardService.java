package com.library.management.service;

import com.library.management.dto.ActivityRow;
import com.library.management.entity.Book;
import com.library.management.entity.IssueBook;
import com.library.management.entity.Reservation;
import com.library.management.repository.BookRepository;
import com.library.management.repository.IssueBookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/** Data for the admin dashboard: chart numbers, extra statistics and recent activity. */
@Service
public class DashboardService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueBookRepository issueRepository;
    private final ReservationRepository reservationRepository;

    public DashboardService(BookRepository bookRepository, MemberRepository memberRepository,
                            IssueBookRepository issueRepository, ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRepository = issueRepository;
        this.reservationRepository = reservationRepository;
    }

    /** Plain lists/numbers only, because this map is written straight into the page as JSON. */
    public Map<String, Object> chartData() {
        LocalDate today = LocalDate.now();
        List<IssueBook> all = issueRepository.findAll();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM");

        List<String> dayLabels = new ArrayList<>();
        List<Long> issuedPerDay = new ArrayList<>();
        List<Long> returnedPerDay = new ArrayList<>();
        for (int i = 13; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            dayLabels.add(d.format(fmt));
            issuedPerDay.add(all.stream().filter(r -> d.equals(r.getIssueDate())).count());
            returnedPerDay.add(all.stream().filter(r -> d.equals(r.getReturnDate())).count());
        }

        long available = bookRepository.countByAvailableTrue();
        long overdue = issueRepository.countByReturnDateIsNullAndDueDateBefore(today);
        long issuedOnTime = Math.max(0, issueRepository.countByReturnDateIsNull() - overdue);

        Map<Long, Long> counts = all.stream()
                .collect(Collectors.groupingBy(IssueBook::getBookId, Collectors.counting()));
        Map<Long, String> titles = new HashMap<>();
        bookRepository.findAllById(counts.keySet()).forEach(b -> titles.put(b.getId(), b.getTitle()));

        List<String> topLabels = new ArrayList<>();
        List<Long> topCounts = new ArrayList<>();
        counts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> {
                    topLabels.add(titles.getOrDefault(e.getKey(), "(deleted book)"));
                    topCounts.add(e.getValue());
                });

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("dayLabels", dayLabels);
        data.put("issuedPerDay", issuedPerDay);
        data.put("returnedPerDay", returnedPerDay);
        data.put("statusData", List.of(available, issuedOnTime, overdue));
        data.put("topLabels", topLabels);
        data.put("topCounts", topCounts);
        return data;
    }

    public Map<String, Object> extraStats() {
        Map<Long, Book> books = bookRepository.findAll().stream()
                .collect(Collectors.toMap(Book::getId, b -> b));
        Map<String, Long> byCategory = issueRepository.findAll().stream()
                .map(i -> books.get(i.getBookId()))
                .filter(b -> b != null && b.getCategory() != null && !b.getCategory().isBlank())
                .collect(Collectors.groupingBy(Book::getCategory, Collectors.counting()));
        String topCategory = byCategory.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");

        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("activeReservations",
                reservationRepository.findByStatusOrderByIdAsc(ReservationService.ACTIVE).size());
        extra.put("topCategory", topCategory);
        return extra;
    }

    public List<ActivityRow> recentActivity(int limit) {
        LocalDate today = LocalDate.now();
        Map<Long, String> titles = new HashMap<>();
        bookRepository.findAll().forEach(b -> titles.put(b.getId(), b.getTitle()));
        Map<Long, String> names = new HashMap<>();
        memberRepository.findAll().forEach(m -> names.put(m.getMemberId(), m.getName()));

        List<ActivityRow> events = new ArrayList<>();
        for (IssueBook i : issueRepository.findAll()) {
            String who = names.getOrDefault(i.getMemberId(), "A member");
            String book = titles.getOrDefault(i.getBookId(), "a book");
            if (i.getIssueDate() != null) {
                events.add(new ActivityRow("Issued", "text-bg-primary", who + " borrowed " + book,
                        when(i.getIssueDate(), today), i.getIssueDate(), i.getBorrowId() * 3));
            }
            if (i.getReturnDate() != null) {
                String fine = (i.getFine() != null && i.getFine() > 0) ? " (fine Rs." + i.getFine() + ")" : "";
                events.add(new ActivityRow("Returned", "text-bg-success", who + " returned " + book + fine,
                        when(i.getReturnDate(), today), i.getReturnDate(), i.getBorrowId() * 3 + 1));
            }
        }
        for (Reservation r : reservationRepository.findAll()) {
            if (r.getReservedDate() == null) continue;
            String who = names.getOrDefault(r.getMemberId(), "A member");
            String book = titles.getOrDefault(r.getBookId(), "a book");
            events.add(new ActivityRow("Reserved", "text-bg-warning", who + " reserved " + book,
                    when(r.getReservedDate(), today), r.getReservedDate(), r.getId() * 3 + 2));
        }

        events.sort(Comparator.comparing(ActivityRow::getDate).thenComparingLong(ActivityRow::getSortKey).reversed());
        return events.stream().limit(limit).toList();
    }

    private String when(LocalDate d, LocalDate today) {
        long days = ChronoUnit.DAYS.between(d, today);
        if (days <= 0) return "Today";
        if (days == 1) return "Yesterday";
        if (days < 7) return days + " days ago";
        return d.format(DateTimeFormatter.ofPattern("dd MMM"));
    }
}
