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

    // 생성자 주입: 저장소와 비밀번호 암호화 도구 두 개를 받는다
    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 아이디가 이미 있나? (컨트롤러가 가입 폼을 검사할 때 쓴다). 읽기만 하므로 클래스의 readOnly 를 따른다
    public boolean isUsernameTaken(String username) {
        return memberRepository.existsByUsername(username);   // SELECT ... WHERE username = ? (있으면 true)
    }

    // 회원 가입: 비밀번호를 해시로 바꿔서 저장하고 새 회원 번호를 돌려준다
    @Transactional
    public Long signup(SignupForm form) {
        // encode: "1234" → "$2a$10$Xk3..." 같은 해시. 같은 비밀번호도 할 때마다 다른 값이 나온다 (소금, salt)
        String encoded = passwordEncoder.encode(form.getPassword());
        // 원래 비밀번호(form.getPassword())는 어디에도 저장하지 않는다. 해시만 저장한다
        return memberRepository.save(new Member(form.getUsername(), encoded, form.getName())).getId();
    }
}
