package com.library.management.controller;

import com.library.management.entity.AppUser;
import com.library.management.repository.UserRepository;
import com.library.management.service.DashboardService;
import com.library.management.service.LibraryService;
import com.library.management.service.RecommendationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final LibraryService libraryService;
    private final DashboardService dashboardService;
    private final RecommendationService recommendationService;
    private final UserRepository userRepository;

    public HomeController(LibraryService libraryService, DashboardService dashboardService,
                          RecommendationService recommendationService, UserRepository userRepository) {
        this.libraryService = libraryService;
        this.dashboardService = dashboardService;
        this.recommendationService = recommendationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("stats", libraryService.stats());

        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (admin) {
            model.addAttribute("charts", dashboardService.chartData());
            model.addAttribute("extra", dashboardService.extraStats());
            model.addAttribute("activity", dashboardService.recentActivity(8));
        } else {
            Long memberId = userRepository.findByUsername(authentication.getName())
                    .map(AppUser::getMemberId).orElse(null);
            model.addAttribute("recommendations", recommendationService.forMember(memberId, 4));
        }
        return "index";
    }
}
