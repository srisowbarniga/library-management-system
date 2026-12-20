package com.library.management.controller;

import com.library.management.entity.AppUser;
import com.library.management.entity.Member;
import com.library.management.repository.MemberRepository;
import com.library.management.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MemberController {

    private final MemberRepository memberRepository;
    private final UserService userService;

    public MemberController(MemberRepository memberRepository, UserService userService) {
        this.memberRepository = memberRepository;
        this.userService = userService;
    }

    @GetMapping("/members")
    public String members(Model model) {
        model.addAttribute("members", memberRepository.findAll());
        return "members";
    }

    @PostMapping("/members/add")
    public String addMember(@RequestParam String name,
                            @RequestParam(required = false) String phone,
                            @RequestParam(required = false) String email,
                            RedirectAttributes ra) {
        Member m = new Member();
        m.setName(name);
        m.setPhone(phone);
        m.setEmail(email);
        memberRepository.save(m);

        AppUser account = userService.createStudentAccount(m);
        ra.addFlashAttribute("success", "Member added. Student login: " + account.getUsername()
                + " / " + UserService.DEFAULT_STUDENT_PASSWORD);
        return "redirect:/members";
    }
}
