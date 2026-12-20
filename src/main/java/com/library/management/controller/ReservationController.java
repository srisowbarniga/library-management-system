package com.library.management.controller;

import com.library.management.entity.AppUser;
import com.library.management.repository.UserRepository;
import com.library.management.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class ReservationController {

    private final ReservationService reservationService;
    private final UserRepository userRepository;

    public ReservationController(ReservationService reservationService, UserRepository userRepository) {
        this.reservationService = reservationService;
        this.userRepository = userRepository;
    }

    private Long memberIdOf(Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(AppUser::getMemberId).orElse(null);
    }

    @PostMapping("/reservations/reserve/{bookId}")
    public String reserve(@PathVariable Long bookId, Principal principal, RedirectAttributes ra) {
        try {
            reservationService.reserve(memberIdOf(principal), bookId);
            ra.addFlashAttribute("success", "Book reserved. See your queue position in My Account.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/search-book";
    }

    @PostMapping("/reservations/cancel/{id}")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            reservationService.cancel(memberIdOf(principal), id);
            ra.addFlashAttribute("success", "Reservation cancelled.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my-account";
    }
}
