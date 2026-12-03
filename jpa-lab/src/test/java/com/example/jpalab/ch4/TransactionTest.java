package com.example.jpalab.ch4;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.member.Member;
import com.example.jpalab.member.Role;
import com.example.jpalab.post.NoTxPostService;
import com.example.jpalab.post.PostService;

/**
 * JPA 교안 4장 - 트랜잭션.
 * PostService(@Transactional 있음) 와 NoTxPostService(없음) 를 같은 상황에서 비교한다.
 */
class TransactionTest extends LabTestSupport {

    @Autowired
    PostService postService;

    @Autowired
    NoTxPostService noTxPostService;

    @Test
    void 트랜잭션_안에서_예외가_나면_모두_되돌린다() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));

        step("PostService.writeTwoThenFail() - 글 두 개를 쓰고 예외");
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> postService.writeTwoThenFail("hong"));
        step("예외: " + e.getMessage());

        long count = postRepository.count();
        step("남은 글 수 = " + count + "  (INSERT 는 나갔지만 rollback 으로 지워졌다)");
        assertThat(count).isZero();
    }

    @Test
    void 트랜잭션이_없으면_반쪽만_남는다() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));

        step("NoTxPostService.writeTwoThenFail() - 같은 일, @Transactional 없음");
        assertThrows(IllegalStateException.class, () -> noTxPostService.writeTwoThenFail("hong"));

        long count = postRepository.count();
        step("남은 글 수 = " + count + "  (save 마다 바로 commit 되어 되돌릴 수 없다)");
        assertThat(count).isEqualTo(2);
    }

    @Test
    void 서비스에서_고치기_변경_감지() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));
        Long id = postService.write("hong", "처음 제목", "처음 내용");

        step("PostService.edit() 호출 - 안에서 save() 를 부르지 않는다");
        postService.edit(id, "고친 제목", "고친 내용");
        step("edit() 이 끝났다 (트랜잭션 commit)");

        assertThat(postRepository.findById(id).orElseThrow().getTitle()).isEqualTo("고친 제목");
    }

    @Test
    void 읽기_전용_트랜잭션에서는_바꿔도_UPDATE_가_없다() {
        memberRepository.save(new Member("hong", "홍길동", Role.USER));
        Long id = postService.write("hong", "처음 제목", "처음 내용");

        step("PostService.editInReadOnly() 호출 - readOnly = true 인 메서드");
        postService.editInReadOnly(id, "고친 제목");
        step("끝났다. UPDATE 가 없다");

        String title = postRepository.findById(id).orElseThrow().getTitle();
        step("DB 의 제목 = " + title);
        assertThat(title).isEqualTo("처음 제목");
    }
}
