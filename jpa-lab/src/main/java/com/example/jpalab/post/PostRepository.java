package com.example.jpalab.post;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 게시글 저장소 (JPA 교안 5·7장).
 */
public interface PostRepository extends JpaRepository<Post, Long> {

    // ---------------- 5장: 쿼리 메서드 (이름을 읽고 SQL 을 만든다) ----------------
    List<Post> findByTitleContaining(String keyword);              // WHERE title LIKE '%keyword%'

    List<Post> findByAuthor_Username(String username);             // 글쓴이(Member)의 username → 회원 테이블과 JOIN

    List<Post> findTop3ByOrderByViewCountDesc();                   // 조회수 많은 순 3개 (FETCH FIRST 3 ROWS)

    List<Post> findByViewCountBetweenOrderByIdAsc(int min, int max);   // WHERE view_count BETWEEN ? AND ? ORDER BY id

    Page<Post> findByTitleContaining(String keyword, Pageable pageable);   // 쪽 나누기 + 정렬 (Pageable 을 주면 된다)

    // ---------------- 5장: @Query - JPQL 을 직접 쓴다 ----------------
    // JPQL 은 테이블이 아니라 "엔티티와 필드" 이름으로 쓴다: Post p, p.author.name
    @Query("select p from Post p where p.author.name = :name order by p.id desc")
    List<Post> findByAuthorName(@Param("name") String name);

    // 엔티티 대신 DTO(PostTitle)로 바로 받는다. new 패키지.클래스(...) 모양
    @Query("select new com.example.jpalab.post.PostTitle(p.id, p.title, p.author.name) from Post p order by p.id")
    List<PostTitle> findTitles();

    // nativeQuery = true : 진짜 SQL (테이블·열 이름). DB 마다 다른 기능을 꼭 써야 할 때만
    @Query(value = "select * from jpa_lab.posts where view_count >= :min order by id", nativeQuery = true)
    List<Post> findPopularNative(@Param("min") int min);

    // 여러 행을 한 번에 고치는 UPDATE (벌크 연산). @Modifying 이 꼭 있어야 한다
    // clearAutomatically = true : 실행 뒤 영속성 컨텍스트를 비워서, 옛 값이 남아 있는 엔티티를 버린다 (3장)
    @Modifying(clearAutomatically = true)
    @Query("update Post p set p.viewCount = 0")
    int resetAllViewCounts();

    // ---------------- 7장: N+1 해결 ----------------
    // fetch join: 글과 글쓴이를 SELECT 한 번에 함께 읽는다
    @Query("select p from Post p join fetch p.author order by p.id")
    List<Post> findAllWithAuthor();

    // @EntityGraph: JPQL 에 join fetch 를 쓰지 않고 "author 도 함께" 라고만 적는다
    @EntityGraph(attributePaths = "author")
    @Query("select p from Post p order by p.id")
    List<Post> findAllWithAuthorGraph();

    // 글 하나 + 댓글 목록까지 한 번에
    @Query("select p from Post p left join fetch p.comments where p.id = :id")
    Optional<Post> findWithComments(@Param("id") Long id);
}
