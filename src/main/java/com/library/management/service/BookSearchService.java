package com.library.management.service;

import com.library.management.entity.Book;
import com.library.management.repository.BookRepository;
import com.library.management.repository.IssueBookRepository;
import com.library.management.repository.ReservationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BookSearchService {

    public static final int PAGE_SIZE = 8;

    private final BookRepository bookRepository;
    private final IssueBookRepository issueRepository;
    private final ReservationRepository reservationRepository;

    public BookSearchService(BookRepository bookRepository, IssueBookRepository issueRepository,
                             ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.issueRepository = issueRepository;
        this.reservationRepository = reservationRepository;
    }

    /** Runs the combined search and puts everything the book list pages need into the model. */
    public void populateModel(Model model, String title, String author, String category,
                              String status, int page) {
        String t = title == null ? "" : title.trim();
        String a = author == null ? "" : author.trim();
        String c = category == null ? "" : category.trim();
        String s = ("available".equals(status) || "issued".equals(status)) ? status : "all";

        Page<Book> results = bookRepository.search(t, a, c, s,
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("title")));

        // For issued books, show the date they are expected back
        Map<Long, LocalDate> dueDates = new HashMap<>();
        List<Long> issuedIds = results.getContent().stream()
                .filter(b -> !Boolean.TRUE.equals(b.getAvailable()))
                .map(Book::getId)
                .toList();
        if (!issuedIds.isEmpty()) {
            issueRepository.findByBookIdInAndReturnDateIsNull(issuedIds)
                    .forEach(i -> dueDates.put(i.getBookId(), i.getDueDate()));
        }

        // How many members are waiting for each book on this page
        Map<Long, Long> waiting = new HashMap<>();
        List<Long> pageIds = results.getContent().stream().map(Book::getId).toList();
        if (!pageIds.isEmpty()) {
            reservationRepository.findByBookIdInAndStatus(pageIds, ReservationService.ACTIVE)
                    .forEach(r -> waiting.merge(r.getBookId(), 1L, Long::sum));
        }

        model.addAttribute("results", results);
        model.addAttribute("dueDates", dueDates);
        model.addAttribute("waiting", waiting);
        model.addAttribute("title", t);
        model.addAttribute("author", a);
        model.addAttribute("category", c);
        model.addAttribute("status", s);
    }
}
