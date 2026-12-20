package com.library.management.service;

import com.library.management.entity.AppUser;
import com.library.management.entity.Member;
import com.library.management.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    public static final String DEFAULT_STUDENT_PASSWORD = "student123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Creates a STUDENT login for a member. Username = email prefix, or member<ID> if no email. */
    public AppUser createStudentAccount(Member member) {
        String base;
        if (member.getEmail() != null && member.getEmail().contains("@")) {
            base = member.getEmail().substring(0, member.getEmail().indexOf('@')).trim().toLowerCase();
        } else {
            base = "member" + member.getMemberId();
        }
        String username = userRepository.existsByUsername(base) ? base + member.getMemberId() : base;
        AppUser user = new AppUser(username, passwordEncoder.encode(DEFAULT_STUDENT_PASSWORD),
                "STUDENT", member.getMemberId());
        return userRepository.save(user);
    }
}
