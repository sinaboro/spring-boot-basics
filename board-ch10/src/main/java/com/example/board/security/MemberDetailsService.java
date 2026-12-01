package com.example.board.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.board.member.Member;
import com.example.board.member.MemberRepository;

/**
 * Spring Security 에게 "회원 정보는 여기서 꺼내 가라" 고 알려 주는 클래스 (10장).
 * 로그인할 때 Security 가 loadUserByUsername(입력한 아이디) 를 부르고,
 * 돌려받은 비밀번호 해시와 입력한 비밀번호를 PasswordEncoder 로 비교한다.
 */
@Service
public class MemberDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    public MemberDetailsService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Member member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " 회원이 없습니다."));
        return User.withUsername(member.getUsername())   // 로그인한 사람의 이름표 (Principal.getName())
                .password(member.getPassword())          // DB 에 저장된 해시
                .roles("USER")                           // 권한. 이 과정에서는 모두 USER 하나
                .build();
    }
}
