package com.library.management.config;

import com.library.management.entity.AppUser;
import com.library.management.entity.Member;
import com.library.management.repository.MemberRepository;
import com.library.management.repository.UserRepository;
import com.library.management.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the admin login and a student login for every member that has none yet. */
@Component
@Order(2)
public class UserSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // Set ADMIN_PASSWORD in the cloud; the default is only for local demo use
    @Value("${ADMIN_PASSWORD:admin123}")
    private String adminPassword;

    public UserSeeder(UserRepository userRepository, MemberRepository memberRepository,
                      UserService userService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(new AppUser("admin", passwordEncoder.encode(adminPassword), "ADMIN", null));
        }
        for (Member m : memberRepository.findAll()) {
            if (!userRepository.existsByMemberId(m.getMemberId())) {
                userService.createStudentAccount(m);
            }
        }
    }
}
