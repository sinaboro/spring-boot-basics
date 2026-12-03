package com.example.jpalab.ch3;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.member.Member;
import com.example.jpalab.member.Role;

/**
 * JPA 교안 3장 - 영속성 컨텍스트.
 * EntityManager(em) 를 직접 써서 JPA 가 "언제" SQL 을 보내는지 본다.
 *   em.persist(객체)  : 영속성 컨텍스트에 넣는다 (저장)
 *   em.find(클래스, id): 찾는다
 *   em.flush()        : 지금까지 바뀐 것을 SQL 로 DB 에 보낸다
 *   em.clear()        : 영속성 컨텍스트를 비운다 (들고 있던 객체를 모두 잊는다)
 */
class PersistenceContextTest extends LabTestSupport {

    @Test
    void 일차_캐시_같은_트랜잭션에서_두_번_찾으면_SELECT_는_한_번() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));

        tx.executeWithoutResult(status -> {
            step("첫 번째 em.find");
            Member a = em.find(Member.class, 1L);   // 영속성 컨텍스트에 없다 → SELECT
            step("두 번째 em.find");
            Member b = em.find(Member.class, 1L);   // 이미 있다(1차 캐시) → SQL 없음
            step("a == b ? " + (a == b));           // 같은 객체 (동일성 보장)
            assertThat(a).isSameAs(b);
        });
    }

    @Test
    void 변경_감지_save_없이_값만_바꿔도_UPDATE() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));

        tx.executeWithoutResult(status -> {
            Member m = em.find(Member.class, 1L);
            step("이름을 바꾼다 (save 를 부르지 않는다)");
            m.changeName("홍길순");
            step("트랜잭션이 끝나기 직전");
        });                                          // ← 여기서 commit: 처음 모습과 비교 → 달라졌으면 UPDATE
        step("트랜잭션이 끝났다");

        String name = jdbc.queryForObject("SELECT name FROM jpa_lab.members WHERE id = 1", String.class);
        step("DB 의 이름 = " + name);
        assertThat(name).isEqualTo("홍길순");
    }

    @Test
    void 쓰기_지연_SQL_은_모아_두었다가_flush_때_보낸다() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));
        memberRepository.save(new Member("kim", "김철수", Role.USER));

        tx.executeWithoutResult(status -> {
            Member hong = em.find(Member.class, 1L);
            Member kim = em.find(Member.class, 2L);
            step("두 회원의 이름을 바꾼다");
            hong.changeName("홍길순");
            kim.changeName("김영희");
            step("아직 UPDATE 가 나가지 않았다. em.flush() 호출");
            em.flush();                              // 모아 둔 UPDATE 두 개를 지금 보낸다
            step("flush 끝. 트랜잭션은 아직 열려 있다");
        });
        step("commit 끝");
    }

    @Test
    void JPQL_을_실행하기_전에는_저절로_flush() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));

        tx.executeWithoutResult(status -> {
            Member m = em.find(Member.class, 1L);
            m.changeName("홍길순");
            step("JPQL 로 이름이 홍길순인 회원 수를 센다");
            // JPQL 은 DB 에 바로 묻는다. 바뀐 이름이 DB 에 먼저 들어가 있어야 맞는 답이 나오므로
            // Hibernate 가 JPQL 바로 앞에서 flush(UPDATE) 를 해 준다
            Long count = em.createQuery("select count(m) from Member m where m.name = '홍길순'", Long.class)
                    .getSingleResult();
            step("결과 = " + count);
            assertThat(count).isEqualTo(1L);
        });
    }

    @Test
    void 준영속_detach_한_객체는_바꿔도_UPDATE_가_없다() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));

        tx.executeWithoutResult(status -> {
            Member m = em.find(Member.class, 1L);
            em.detach(m);                            // 영속성 컨텍스트에서 떼어 낸다 → 더는 지켜보지 않는다
            step("detach 뒤 em.contains(m) = " + em.contains(m));
            m.changeName("홍길순");
            step("이름을 바꿨지만 지켜보는 객체가 아니다");
        });
        String name = jdbc.queryForObject("SELECT name FROM jpa_lab.members WHERE id = 1", String.class);
        step("DB 의 이름 = " + name + "  (바뀌지 않았다)");
        assertThat(name).isEqualTo("홍길동");
    }

    @Test
    void 생명주기_비영속_영속_삭제() {
        tx.executeWithoutResult(status -> {
            Member m = new Member("hong", "홍길동", Role.USER);
            step("① new 로 만듦 (비영속)  contains = " + em.contains(m));
            em.persist(m);                           // IDENTITY 전략은 번호를 받아야 하므로 INSERT 를 바로 보낸다
            step("② persist 뒤 (영속)     contains = " + em.contains(m) + ", id = " + m.getId());
            em.remove(m);
            step("③ remove 뒤 (삭제)      contains = " + em.contains(m) + "  → DELETE 는 commit 때");
        });
        step("commit 끝");
    }
}
