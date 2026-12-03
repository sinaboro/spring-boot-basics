package com.example.jpalab;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import com.example.jpalab.member.Member;
import com.example.jpalab.member.MemberRepository;
import com.example.jpalab.member.Role;

/**
 * JPA 실습 프로젝트의 시작점 (JPA 교안 1장).
 * 웹 서버가 없는 프로젝트라, 실행하면 테이블을 만들고 회원 한 명을 저장해 본 뒤 끝난다.
 * 나머지 실습은 src/test 의 테스트 코드로 한다 (장마다 테스트 클래스 하나).
 */
@SpringBootApplication
@EnableJpaAuditing   // @CreatedDate·@LastModifiedDate 가 동작하도록 켠다 (2장 BaseTimeEntity)
public class JpaLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(JpaLabApplication.class, args);
    }

    /**
     * CommandLineRunner: 스프링이 다 켜진 뒤 한 번 실행되는 코드.
     * 저장(save) 한 줄이 어떤 SQL 이 되는지 콘솔에서 보자.
     * @Profile("!test"): 테스트(@ActiveProfiles("test"))를 돌릴 때는 실행하지 않는다.
     */
    @Bean
    @Profile("!test")
    CommandLineRunner hello(MemberRepository memberRepository) {
        return args -> {
            System.out.println("▶ 회원 한 명 저장");
            Member saved = memberRepository.save(new Member("hong", "홍길동", Role.USER));   // INSERT
            System.out.println("▶ 저장된 번호(id) = " + saved.getId());
            System.out.println("▶ 전체 회원 수 = " + memberRepository.count());                // SELECT count(*)
        };
    }
}
