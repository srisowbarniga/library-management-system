package com.library.management.service;

import com.library.management.dto.IssueRow;
import com.library.management.entity.Book;
import com.library.management.entity.IssueBook;
import com.library.management.entity.Reservation;
import com.library.management.repository.BookRepository;
import com.library.management.repository.IssueBookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LibraryService {

    public static final int LOAN_DAYS = 14;
    public static final double FINE_PER_DAY = 5.0;
    public static final int MAX_BOOKS_PER_MEMBER = 3;

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueBookRepository issueRepository;
    private final ReservationRepository reservationRepository;

    public LibraryService(BookRepository bookRepository,
                          MemberRepository memberRepository,
                          IssueBookRepository issueRepository,
                          ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRepository = issueRepository;
        this.reservationRepository = reservationRepository;
    }

    /** Issue a book to a member. Throws IllegalArgumentException with a friendly message on failure. */
    @Transactional
    public IssueBook issue(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found."));
        if (!Boolean.TRUE.equals(book.getAvailable())) {
            throw new IllegalArgumentException("'" + book.getTitle() + "' is already issued.");
        }
        if (!memberRepository.existsById(memberId)) {
            throw new IllegalArgumentException("Member not found.");
        }

        long current = issueRepository.countByMemberIdAndReturnDateIsNull(memberId);
        if (current >= MAX_BOOKS_PER_MEMBER) {
            throw new IllegalArgumentException("This member already has " + current
                    + " books. The limit is " + MAX_BOOKS_PER_MEMBER + ". Return a book first.");
        }

        List<Reservation> queue = reservationRepository
                .findByBookIdAndStatusOrderByIdAsc(bookId, ReservationService.ACTIVE);
        if (!queue.isEmpty() && !queue.get(0).getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("'" + book.getTitle() + "' is reserved for another member.");
        }

        LocalDate today = LocalDate.now();
        IssueBook issue = new IssueBook();
        issue.setBookId(bookId);
        issue.setMemberId(memberId);
        issue.setIssueDate(today);
        issue.setDueDate(today.plusDays(LOAN_DAYS));
        issue.setFine(0.0);
        issueRepository.save(issue);

        book.setAvailable(false);
        bookRepository.save(book);

        // the member's own reservation (if any) is now fulfilled
        for (Reservation r : queue) {
            if (r.getMemberId().equals(memberId)) {
                r.setStatus(ReservationService.FULFILLED);
                reservationRepository.save(r);
            }
        }
        return issue;
    }

    /** Return a book, calculate the fine and make the book available again. */
    @Transactional
    public IssueBook returnBook(Long borrowId) {
        IssueBook issue = issueRepository.findById(borrowId)
                .orElseThrow(() -> new IllegalArgumentException("Borrow record not found."));
        if (issue.getReturnDate() != null) {
            throw new IllegalArgumentException("This book is already returned.");
        }

        LocalDate today = LocalDate.now();
        long late = Math.max(0, ChronoUnit.DAYS.between(issue.getDueDate(), today));
        issue.setReturnDate(today);
        issue.setFine(late * FINE_PER_DAY);
        issueRepository.save(issue);

        bookRepository.findById(issue.getBookId()).ifPresent(b -> {
            b.setAvailable(true);
            bookRepository.save(b);
        });
        return issue;
    }

    /** Numbers for the dashboard and reports. */
    public Map<String, Object> stats() {
        LocalDate today = LocalDate.now();
        double finesCollected = issueRepository.findAll().stream()
                .filter(i -> i.getReturnDate() != null && i.getFine() != null)
                .mapToDouble(IssueBook::getFine)
                .sum();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalBooks", bookRepository.count());
        stats.put("totalMembers", memberRepository.count());
        stats.put("issuedBooks", issueRepository.countByReturnDateIsNull());
        stats.put("availableBooks", bookRepository.countByAvailableTrue());
        stats.put("overdueBooks", issueRepository.countByReturnDateIsNullAndDueDateBefore(today));
        stats.put("finesCollected", finesCollected);
        return stats;
    }

    /** Converts raw records into rows with book title, member name, days late and fine. */
    public List<IssueRow> toRows(List<IssueBook> issues) {
        Set<Long> bookIds = issues.stream().map(IssueBook::getBookId).collect(Collectors.toSet());
        Set<Long> memberIds = issues.stream().map(IssueBook::getMemberId).collect(Collectors.toSet());

        Map<Long, String> titles = new HashMap<>();
        bookRepository.findAllById(bookIds).forEach(b -> titles.put(b.getId(), b.getTitle()));
        Map<Long, String> names = new HashMap<>();
        memberRepository.findAllById(memberIds).forEach(m -> names.put(m.getMemberId(), m.getName()));

        LocalDate today = LocalDate.now();
        List<IssueRow> rows = new ArrayList<>();
        for (IssueBook i : issues) {
            boolean returned = i.getReturnDate() != null;
            LocalDate end = returned ? i.getReturnDate() : today;
            long late = i.getDueDate() == null ? 0 : Math.max(0, ChronoUnit.DAYS.between(i.getDueDate(), end));
            rows.add(new IssueRow(
                    i.getBorrowId(),
                    i.getBookId(), titles.getOrDefault(i.getBookId(), "(deleted book)"),
                    i.getMemberId(), names.getOrDefault(i.getMemberId(), "(deleted member)"),
                    i.getIssueDate(), i.getDueDate(), i.getReturnDate(),
                    late, late * FINE_PER_DAY, !returned && late > 0, returned));
        }
        return rows;
    }
}
