package com.library.management.controller;

import com.library.management.dto.IssueRow;
import com.library.management.entity.AppUser;
import com.library.management.entity.IssueBook;
import com.library.management.repository.IssueBookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.repository.UserRepository;
import com.library.management.service.LibraryService;
import com.library.management.service.RecommendationService;
import com.library.management.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
public class MyAccountController {

    private final LibraryService service;
    private final ReservationService reservationService;
    private final RecommendationService recommendationService;
    private final IssueBookRepository issueRepository;
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;

    public MyAccountController(LibraryService service, ReservationService reservationService,
                               RecommendationService recommendationService,
                               IssueBookRepository issueRepository, UserRepository userRepository,
                               MemberRepository memberRepository) {
        this.service = service;
        this.reservationService = reservationService;
        this.recommendationService = recommendationService;
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
    }

    @GetMapping("/my-account")
    public String myAccount(Principal principal, Model model) {
        AppUser user = userRepository.findByUsername(principal.getName()).orElseThrow();

        List<IssueBook> records = user.getMemberId() == null
                ? List.of()
                : issueRepository.findByMemberIdOrderByBorrowIdDesc(user.getMemberId());
        List<IssueRow> rows = service.toRows(records);

        String memberName = user.getMemberId() == null ? user.getUsername()
                : memberRepository.findById(user.getMemberId()).map(m -> m.getName()).orElse(user.getUsername());
        double finesDue = rows.stream().filter(r -> !r.isReturned()).mapToDouble(IssueRow::getFine).sum();
        long borrowedNow = rows.stream().filter(r -> !r.isReturned()).count();

        model.addAttribute("rows", rows);
        model.addAttribute("memberName", memberName);
        model.addAttribute("finesDue", finesDue);
        model.addAttribute("borrowedNow", borrowedNow);
        model.addAttribute("maxBooks", LibraryService.MAX_BOOKS_PER_MEMBER);
        model.addAttribute("reservations", reservationService.activeFor(user.getMemberId()));
        model.addAttribute("recommendations", recommendationService.forMember(user.getMemberId(), 4));
        return "my-account";
    }
}
