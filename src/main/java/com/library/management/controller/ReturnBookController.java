package com.library.management.controller;

import com.library.management.entity.IssueBook;
import com.library.management.repository.IssueBookRepository;
import com.library.management.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReturnBookController {

    private final LibraryService service;
    private final IssueBookRepository issueRepository;

    public ReturnBookController(LibraryService service, IssueBookRepository issueRepository) {
        this.service = service;
        this.issueRepository = issueRepository;
    }

    @GetMapping("/return-books")
    public String returnPage(Model model) {
        model.addAttribute("active", service.toRows(issueRepository.findByReturnDateIsNullOrderByDueDateAsc()));
        model.addAttribute("history", service.toRows(
                issueRepository.findByReturnDateIsNotNullOrderByReturnDateDesc().stream().limit(20).toList()));
        model.addAttribute("finePerDay", LibraryService.FINE_PER_DAY);
        return "return-books";
    }

    @PostMapping("/return-books/return/{id}")
    public String returnBook(@PathVariable Long id, RedirectAttributes ra) {
        try {
            IssueBook issue = service.returnBook(id);
            double fine = issue.getFine() == null ? 0 : issue.getFine();
            ra.addFlashAttribute("success", fine > 0
                    ? "Book returned late. Fine to collect: Rs." + fine
                    : "Book returned on time. No fine.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/return-books";
    }
}
