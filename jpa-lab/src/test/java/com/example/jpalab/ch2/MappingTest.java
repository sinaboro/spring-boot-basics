package com.example.jpalab.ch2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.member.Member;
import com.example.jpalab.member.Role;

/**
 * JPA 교안 2장 - 엔티티 매핑.
 * IntelliJ: 클래스나 메서드 왼쪽의 ▶ 를 눌러 실행하고, 아래 실행 창에 찍힌 SQL 을 본다.
 */
class MappingTest extends LabTestSupport {

    @Test
    void 엔티티를_저장하면_INSERT_가_나간다() {
        step("save() 호출");
        Member saved = memberRepository.save(new Member("hong", "홍길동", Role.USER));
        step("저장된 객체: " + saved + ", 만든 시각 = " + saved.getCreatedAt());

        step("DB 에 정말 들어갔는지 SQL 로 직접 확인 (JDBC)");
        jdbc.queryForList("SELECT id, username, name, role FROM jpa_lab.members")
                .forEach(row -> System.out.println("  " + row));

        assertThat(saved.getId()).isEqualTo(1L);   // 번호는 DB 가 매겼다
    }

    @Test
    void 고친_시각은_저절로_바뀐다() throws InterruptedException {
        Member saved = memberRepository.save(new Member("hong", "홍길동", Role.USER));
        step("처음:   createdAt=" + saved.getCreatedAt() + ", updatedAt=" + saved.getUpdatedAt());

        Thread.sleep(1000);   // 시각 차이가 보이도록 1초 쉰다
        tx.executeWithoutResult(status -> {
            Member m = memberRepository.findById(1L).orElseThrow();
            m.changeName("홍길순");                 // save() 없이 값만 바꾼다 → 트랜잭션 끝에 UPDATE (3장 변경 감지)
        });

        Member after = memberRepository.findById(1L).orElseThrow();
        step("고친 뒤: createdAt=" + after.getCreatedAt() + ", updatedAt=" + after.getUpdatedAt());
        assertThat(after.getUpdatedAt()).isAfter(after.getCreatedAt());
    }

    @Test
    void Transient_필드는_저장되지_않는다() {
        Member m = new Member("hong", "홍길동", Role.USER);
        step("new 로 만든 직후 justJoined = " + m.isJustJoined());
        memberRepository.save(m);

        Member fromDb = tx.execute(status -> {
            em.clear();                            // 들고 있던 객체를 버리고 DB 에서 새로 읽게 한다
            return memberRepository.findById(1L).orElseThrow();
        });
        step("DB 에서 다시 읽은 justJoined = " + fromDb.isJustJoined() + "  (열이 없으니 기본값 false)");
        assertThat(fromDb.isJustJoined()).isFalse();
    }

    @Test
    void 같은_아이디를_두_번_저장하면_UNIQUE_위반() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));
        step("같은 username 으로 한 번 더 저장");
        DataIntegrityViolationException e = assertThrows(DataIntegrityViolationException.class,
                () -> memberRepository.save(new Member("hong", "가짜홍", Role.USER)));
        step("예외: " + e.getClass().getSimpleName());
    }
}
