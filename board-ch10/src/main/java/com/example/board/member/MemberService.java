package com.example.board.member;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 회원 업무 로직 (10장). */
@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;   // SecurityConfig 에서 만든 BCryptPasswordEncoder 빈

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean isUsernameTaken(String username) {
        return memberRepository.existsByUsername(username);
    }

    @Transactional
    public Long signup(SignupForm form) {
        // encode: "1234" → "$2a$10$Xk3..." 같은 해시. 같은 비밀번호도 할 때마다 다른 값이 나온다 (소금, salt)
        String encoded = passwordEncoder.encode(form.getPassword());
        return memberRepository.save(new Member(form.getUsername(), encoded, form.getName())).getId();
    }
}
