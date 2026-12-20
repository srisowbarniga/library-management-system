package com.library.management.controller;

import com.library.management.repository.IssueBookRepository;
import com.library.management.service.LibraryService;
import com.library.management.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class ReportsController {

    private final LibraryService service;
    private final ReservationService reservationService;
    private final IssueBookRepository issueRepository;

    public ReportsController(LibraryService service, ReservationService reservationService,
                             IssueBookRepository issueRepository) {
        this.service = service;
        this.reservationService = reservationService;
        this.issueRepository = issueRepository;
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("stats", service.stats());
        model.addAttribute("overdue", service.toRows(
                issueRepository.findByReturnDateIsNullAndDueDateBeforeOrderByDueDateAsc(LocalDate.now())));
        model.addAttribute("reservations", reservationService.allActive());
        return "reports";
    }
}
