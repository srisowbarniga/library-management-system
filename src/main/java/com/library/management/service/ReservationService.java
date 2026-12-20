package com.library.management.service;

import com.library.management.dto.ReservationRow;
import com.library.management.entity.Book;
import com.library.management.entity.Reservation;
import com.library.management.repository.BookRepository;
import com.library.management.repository.IssueBookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReservationService {

    public static final String ACTIVE = "ACTIVE";
    public static final String FULFILLED = "FULFILLED";
    public static final String CANCELLED = "CANCELLED";

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueBookRepository issueRepository;

    public ReservationService(ReservationRepository reservationRepository, BookRepository bookRepository,
                              MemberRepository memberRepository, IssueBookRepository issueRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRepository = issueRepository;
    }

    /** A student joins the queue for a book that is currently issued (or already on hold). */
    @Transactional
    public void reserve(Long memberId, Long bookId) {
        if (memberId == null) {
            throw new IllegalArgumentException("Your account is not linked to a library member.");
        }
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found."));

        boolean hasQueue = !reservationRepository.findByBookIdAndStatusOrderByIdAsc(bookId, ACTIVE).isEmpty();
        if (Boolean.TRUE.equals(book.getAvailable()) && !hasQueue) {
            throw new IllegalArgumentException("'" + book.getTitle() + "' is available now. Collect it from the library.");
        }
        boolean alreadyHasIt = issueRepository.findByBookIdInAndReturnDateIsNull(List.of(bookId)).stream()
                .anyMatch(i -> memberId.equals(i.getMemberId()));
        if (alreadyHasIt) {
            throw new IllegalArgumentException("You already have '" + book.getTitle() + "' issued.");
        }
        if (reservationRepository.existsByBookIdAndMemberIdAndStatus(bookId, memberId, ACTIVE)) {
            throw new IllegalArgumentException("You have already reserved '" + book.getTitle() + "'.");
        }

        Reservation r = new Reservation();
        r.setBookId(bookId);
        r.setMemberId(memberId);
        r.setReservedDate(LocalDate.now());
        r.setStatus(ACTIVE);
        reservationRepository.save(r);
    }

    @Transactional
    public void cancel(Long memberId, Long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));
        if (memberId == null || !memberId.equals(r.getMemberId())) {
            throw new IllegalArgumentException("You can only cancel your own reservations.");
        }
        if (!ACTIVE.equals(r.getStatus())) {
            throw new IllegalArgumentException("This reservation is no longer active.");
        }
        r.setStatus(CANCELLED);
        reservationRepository.save(r);
    }

    public List<ReservationRow> activeFor(Long memberId) {
        if (memberId == null) return List.of();
        return toRows(reservationRepository.findByMemberIdAndStatusOrderByIdAsc(memberId, ACTIVE));
    }

    public List<ReservationRow> allActive() {
        return toRows(reservationRepository.findByStatusOrderByIdAsc(ACTIVE));
    }

    private List<ReservationRow> toRows(List<Reservation> reservations) {
        Map<Long, String> memberNames = new HashMap<>();
        List<ReservationRow> rows = new ArrayList<>();
        for (Reservation r : reservations) {
            Book book = bookRepository.findById(r.getBookId()).orElse(null);
            String memberName = memberNames.computeIfAbsent(r.getMemberId(),
                    id -> memberRepository.findById(id).map(m -> m.getName()).orElse("(deleted member)"));

            List<Reservation> queue = reservationRepository.findByBookIdAndStatusOrderByIdAsc(r.getBookId(), ACTIVE);
            int position = 1;
            for (int i = 0; i < queue.size(); i++) {
                if (queue.get(i).getId().equals(r.getId())) {
                    position = i + 1;
                }
            }
            boolean ready = book != null && Boolean.TRUE.equals(book.getAvailable()) && position == 1;
            rows.add(new ReservationRow(r.getId(), book == null ? "(deleted book)" : book.getTitle(),
                    memberName, r.getReservedDate(), position, ready));
        }
        return rows;
    }
}
