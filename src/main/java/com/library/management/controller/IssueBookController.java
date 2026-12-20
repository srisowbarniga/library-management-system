package com.library.management.controller;

import com.library.management.repository.BookRepository;
import com.library.management.repository.IssueBookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.service.LibraryService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class IssueBookController {

    private final LibraryService service;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueBookRepository issueRepository;

    public IssueBookController(LibraryService service, BookRepository bookRepository,
                               MemberRepository memberRepository, IssueBookRepository issueRepository) {
        this.service = service;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRepository = issueRepository;
    }

    @GetMapping("/issue-books")
    public String issuePage(Model model) {
        model.addAttribute("availableBooks", bookRepository.findByAvailableTrue());
        model.addAttribute("members", memberRepository.findAll());
        model.addAttribute("issues",
                service.toRows(issueRepository.findAll(Sort.by(Sort.Direction.DESC, "borrowId"))));
        model.addAttribute("loanDays", LibraryService.LOAN_DAYS);
        model.addAttribute("maxBooks", LibraryService.MAX_BOOKS_PER_MEMBER);
        return "issue-books";
    }

    @PostMapping("/issue-books/issue")
    public String issue(@RequestParam Long bookId, @RequestParam Long memberId, RedirectAttributes ra) {
        try {
            service.issue(bookId, memberId);
            ra.addFlashAttribute("success",
                    "Book issued. Due in " + LibraryService.LOAN_DAYS + " days.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/issue-books";
    }
}
