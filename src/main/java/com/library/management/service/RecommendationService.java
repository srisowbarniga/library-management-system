package com.library.management.service;

import com.library.management.dto.Recommendation;
import com.library.management.entity.Book;
import com.library.management.entity.IssueBook;
import com.library.management.repository.BookRepository;
import com.library.management.repository.IssueBookRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Recommends books from a member's borrowing history:
 * same category (strongest), same author, then overall popularity.
 * A member with no history gets the most popular books.
 */
@Service
public class RecommendationService {

    private record Scored(Book book, long score, String reason) {}

    private final BookRepository bookRepository;
    private final IssueBookRepository issueRepository;

    public RecommendationService(BookRepository bookRepository, IssueBookRepository issueRepository) {
        this.bookRepository = bookRepository;
        this.issueRepository = issueRepository;
    }

    public List<Recommendation> forMember(Long memberId, int limit) {
        List<Book> books = bookRepository.findAll();
        Map<Long, Book> byId = books.stream().collect(Collectors.toMap(Book::getId, b -> b));
        List<IssueBook> allIssues = issueRepository.findAll();

        Map<Long, Long> popularity = allIssues.stream()
                .collect(Collectors.groupingBy(IssueBook::getBookId, Collectors.counting()));

        Set<Long> mine = new HashSet<>();
        Map<String, Integer> categories = new HashMap<>();
        Map<String, Integer> authors = new HashMap<>();
        if (memberId != null) {
            for (IssueBook i : allIssues) {
                if (!memberId.equals(i.getMemberId())) continue;
                mine.add(i.getBookId());
                Book b = byId.get(i.getBookId());
                if (b == null) continue;
                if (b.getCategory() != null && !b.getCategory().isBlank()) {
                    categories.merge(b.getCategory().toLowerCase(), 1, Integer::sum);
                }
                if (b.getAuthor() != null && !b.getAuthor().isBlank()) {
                    authors.merge(b.getAuthor().toLowerCase(), 1, Integer::sum);
                }
            }
        }

        List<Scored> scored = new ArrayList<>();
        for (Book b : books) {
            if (mine.contains(b.getId())) continue; // already borrowed by this member
            int cat = b.getCategory() == null ? 0 : categories.getOrDefault(b.getCategory().toLowerCase(), 0);
            int auth = b.getAuthor() == null ? 0 : authors.getOrDefault(b.getAuthor().toLowerCase(), 0);
            long pop = popularity.getOrDefault(b.getId(), 0L);
            long score = cat * 10L + auth * 5L + pop + (Boolean.TRUE.equals(b.getAvailable()) ? 1 : 0);

            String reason;
            if (cat > 0) {
                reason = "Because you borrowed " + b.getCategory() + " books";
            } else if (auth > 0) {
                reason = "More from " + b.getAuthor();
            } else {
                reason = "Popular in the library";
            }
            scored.add(new Scored(b, score, reason));
        }

        scored.sort(Comparator.comparingLong(Scored::score).reversed()
                .thenComparing(s -> s.book().getTitle() == null ? "" : s.book().getTitle()));

        List<Recommendation> result = new ArrayList<>();
        for (Scored s : scored) {
            if (result.size() >= limit) break;
            Book b = s.book();
            result.add(new Recommendation(b.getId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                    Boolean.TRUE.equals(b.getAvailable()), s.reason()));
        }
        return result;
    }
}
