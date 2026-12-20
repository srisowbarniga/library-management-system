package com.library.management.config;

import com.library.management.entity.Book;
import com.library.management.entity.IssueBook;
import com.library.management.entity.Member;
import com.library.management.repository.BookRepository;
import com.library.management.repository.IssueBookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.service.LibraryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Adds demo data on startup, ONLY when there are no members and no issue records yet.
 * Dates are relative to today, so the overdue examples are always overdue.
 */
@Component
@Order(1)
public class DataSeeder implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueBookRepository issueRepository;

    public DataSeeder(BookRepository bookRepository, MemberRepository memberRepository,
                      IssueBookRepository issueRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRepository = issueRepository;
    }

    @Override
    public void run(String... args) {
        if (memberRepository.count() > 0 || issueRepository.count() > 0) {
            return; // real data exists, do nothing
        }

        addBook("Clean Code", "Robert C. Martin", "Programming", 450.0);
        addBook("Head First Java", "Kathy Sierra", "Programming", 520.0);
        addBook("Effective Java", "Joshua Bloch", "Programming", 600.0);
        addBook("Spring in Action", "Craig Walls", "Programming", 580.0);
        addBook("Atomic Habits", "James Clear", "Self Help", 399.0);
        addBook("Wings of Fire", "A.P.J. Abdul Kalam", "Biography", 250.0);
        addBook("The Alchemist", "Paulo Coelho", "Fiction", 299.0);
        addBook("Ponniyin Selvan", "Kalki Krishnamurthy", "Fiction", 350.0);
        addBook("Digital Electronics", "M. Morris Mano", "Electronics", 420.0);
        addBook("Microprocessors and Microcontrollers", "Krishna Kant", "Electronics", 380.0);
        addBook("Introduction to Algorithms", "Thomas H. Cormen", "Computer Science", 850.0);
        addBook("Database System Concepts", "Abraham Silberschatz", "Computer Science", 700.0);

        List<Member> members = memberRepository.saveAll(List.of(
                member("Arun Kumar", "9876500001", "arun.kumar@example.com"),
                member("Priya Lakshmi", "9876500002", "priya.lakshmi@example.com"),
                member("Karthik Raja", "9876500003", "karthik.raja@example.com"),
                member("Divya Bharathi", "9876500004", "divya.bharathi@example.com"),
                member("Mohamed Rafi", "9876500005", "mohamed.rafi@example.com")));

        // issue(book title, member, issued N days ago, returned N days ago or null if still with the member)
        issue("Clean Code", members.get(0), 20, null);          // overdue by 6 days -> Rs.30
        issue("Atomic Habits", members.get(2), 30, null);       // overdue by 16 days -> Rs.80
        issue("Head First Java", members.get(1), 5, null);      // on time
        issue("Wings of Fire", members.get(3), 25, 8);          // returned 3 days late -> Rs.15
        issue("Effective Java", members.get(4), 12, 3);         // returned on time
    }

    private void addBook(String title, String author, String category, double price) {
        if (!bookRepository.findByTitleContainingIgnoreCase(title).isEmpty()) {
            return; // already there
        }
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setCategory(category);
        b.setPrice(price);
        b.setAvailable(true);
        bookRepository.save(b);
    }

    private Member member(String name, String phone, String email) {
        Member m = new Member();
        m.setName(name);
        m.setPhone(phone);
        m.setEmail(email);
        return m;
    }

    private void issue(String title, Member member, int issuedDaysAgo, Integer returnedDaysAgo) {
        Book book = bookRepository.findByTitleContainingIgnoreCase(title).get(0);
        LocalDate today = LocalDate.now();
        LocalDate issued = today.minusDays(issuedDaysAgo);
        LocalDate due = issued.plusDays(LibraryService.LOAN_DAYS);

        IssueBook record = new IssueBook();
        record.setBookId(book.getId());
        record.setMemberId(member.getMemberId());
        record.setIssueDate(issued);
        record.setDueDate(due);
        record.setFine(0.0);

        if (returnedDaysAgo != null) {
            LocalDate returned = today.minusDays(returnedDaysAgo);
            long late = Math.max(0, ChronoUnit.DAYS.between(due, returned));
            record.setReturnDate(returned);
            record.setFine(late * LibraryService.FINE_PER_DAY);
            book.setAvailable(true);
        } else {
            book.setAvailable(false);
        }
        issueRepository.save(record);
        bookRepository.save(book);
    }
}
