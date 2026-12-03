# 부록 A. 확인 문제 풀이

## 1장

1. Object-Relational Mapping(객체-관계 매핑). 자바 객체와 데이터베이스 테이블 사이의 옮겨 담기(SQL 만들기, 결과를 객체로)를 대신 해 준다.
2. `@Entity` 는 JPA(표준, `jakarta.persistence`), `JpaRepository` 는 Spring Data JPA.
3. `create` 는 시작할 때 테이블을 지우고 새로 만든다. `update` 는 있는 테이블을 두고, 엔티티에 새로 생긴 테이블·열만 더한다.
4. 프로그램을 켤 때마다 테이블이 지워져 **모든 데이터가 사라진다.**
5. 값을 SQL 글자에 붙이지 않고 따로 보내면, 사용자가 입력한 값에 SQL 이 섞여 있어도 SQL 로 실행되지 않는다 (SQL 주입 공격 방지).

실습 3: `update` 로 두 번 실행하면 첫 번째 실행의 hong 이 남아 있어서, 두 번째에 같은 username 을 또 넣다가 **UNIQUE 위반 오류**로 멈춘다. `create` 는 매번 테이블을 새로 만들어 비어 있으므로 괜찮았다.

## 2장

1. `nickname varchar(255)` - null 을 허용하는 열.
2. 순서 번호를 저장하므로, enum 중간에 값을 끼우거나 순서를 바꾸면 이미 저장된 번호가 다른 값으로 읽힌다. 예: USER=0, ADMIN=1 로 저장한 뒤 맨 앞에 GUEST 를 넣으면 0 이 GUEST 가 되어 모든 회원이 손님이 된다.
3. `@Entity` 는 테이블 하나와 짝이 된다. `@MappedSuperclass` 는 테이블이 되지 않고, 물려받은 엔티티의 테이블에 자기 필드를 열로 더해 준다.
4. 처음 저장한 뒤 바뀌면 안 되는 값(만든 시각, 만든 사람 등)을 UPDATE 문에서 빼서 지킬 때.
5. JPA 가 DB 에서 읽은 행으로 객체를 만들 때 먼저 빈 생성자로 만든 뒤 필드를 채우기 때문이다.

## 3장

1. 1번. 두 번째부터는 1차 캐시에서 돌려준다.
2. 1차 캐시의 엔티티마다 **스냅샷(처음 읽은 값)과 지금 값**을 비교한다. flush 할 때(보통 commit 직전).
3. flush 는 모아 둔 SQL 을 DB 로 **보내는** 것이고, commit 은 트랜잭션을 **확정**하는 것이다. flush 뒤에도 rollback 하면 없던 일이 된다.
4. 영속성 컨텍스트는 엔티티를 id 로 들고 있어야 하는데, IDENTITY 는 INSERT 를 해야 DB 가 id 를 매겨 주기 때문이다.
5. 컨트롤러에서는 서비스의 트랜잭션이 이미 끝나 엔티티가 **준영속**이다. 변경 감지가 일어나지 않는다. 값 바꾸기는 서비스의 트랜잭션 안에서 해야 한다.

실습 1: `em.clear()` 를 넣으면 두 번째 find 도 SELECT 가 나가고, 서로 다른 객체가 되어 `a == b` 는 false.
실습 2: 원래 값과 같으면 스냅샷과 다르지 않으므로 UPDATE 가 나가지 않는다.
실습 3: commit 때 (`}` 를 지날 때) 함께 나간다.

## 4장

1. 계좌 이체(빼기 + 넣기), 주문(주문 저장 + 재고 줄이기), 글 쓰기 + 포인트 주기 등.
2. `IllegalArgumentException` (RuntimeException) 은 rollback, `IOException` (체크 예외) 은 기본으로 commit. 체크 예외에도 되돌리려면 `rollbackFor`.
3. 값은 자바 객체에서만 바뀌고, flush 를 하지 않으므로 UPDATE 가 나가지 않는다.
4. 서비스 메서드 하나가 업무 하나이고, 여러 저장소를 쓰는 일을 한 트랜잭션으로 묶어야 하기 때문이다. 컨트롤러는 요청·응답만 다룬다.
5. `@Transactional` 은 Spring 이 감싼 대리 객체(프록시)를 거쳐 부를 때만 동작한다. `this.save()` 는 대리 객체를 거치지 않고 원래 객체를 바로 부른다.

실습 1: 체크 예외는 rollback 되지 않아 글 2개가 남는다.
실습 3: NoTxPostService 에도 트랜잭션이 생겨 예외 때 rollback 되므로 남은 글이 0 개 → "반쪽만 남는다" 테스트(2개를 기대)가 실패한다.

## 5장

1. `select count(*) from posts p join members a on a.id = p.author_id where a.username = ?`
2. 이번 쪽의 내용을 읽는 SQL 하나, 전체 쪽 수를 알기 위해 전체 개수를 세는 count SQL 하나.
3. 아니다. 엔티티 클래스 이름이다. (테이블 이름은 `members`)
4. 필요한 열만 SELECT 하므로 가볍고, 엔티티를 밖으로 내보내지 않아도 된다 (지연 로딩 걱정이 없다).
5. 벌크 연산은 영속성 컨텍스트를 거치지 않고 DB 를 바로 바꾸므로, 이미 1차 캐시에 들고 있던 엔티티는 옛 값을 그대로 갖고 있다.

실습 2: 1번 쪽(두 번째 쪽)에 4개씩이면 글 6개 중 2개, `hasNext()` 는 false.
실습 4: 영속성 컨텍스트에 옛 엔티티가 남아 있어 `findById` 가 1차 캐시에서 200 을 돌려준다 (SELECT 가 나가지 않는다).

## 6장

1. posts 테이블에 `author_id` 외래 키 열(그리고 members.id 를 가리키는 외래 키 제약).
2. EAGER. `@ManyToOne(fetch = FetchType.LAZY)` 로 바꿔 쓴다.
3. 외래 키를 가진 쪽(`@ManyToOne`, `@JoinColumn` 이 있는 쪽). 주인이 아닌 쪽(mappedBy)에만 넣으면 외래 키가 저장되지 않는다 (null).
4. 상대 엔티티(Comment)에 있는, 주인 쪽 **필드 이름** `post`.
5. 글을 지울 때 그 글쓴이 **회원까지 지워진다** (그 회원의 다른 글이 있으면 외래 키 오류).

실습 2: cascade 가 없으면 `save(post)` 가 댓글을 저장하지 않는다. 댓글 INSERT 가 나가지 않아 `hasSize(2)` 가 실패한다 (저장 안 한 댓글을 가리킨다는 오류가 나기도 한다).
실습 3: DELETE 대신 `update comments set post_id=null ...` 이 나간다 (편의 메서드가 주인 쪽을 null 로 바꿨으므로). 1번 글의 댓글은 1개로 줄지만, 댓글 행은 글 없이 남는다.

## 7장

1. Member 를 물려받은 **프록시(가짜 객체)**. id 만 알고 나머지 값은 처음 쓸 때 SELECT 해서 채운다.
2. 프록시를 채우려 했는데 영속성 컨텍스트(세션)가 이미 닫혀 DB 에 물어볼 수 없다는 뜻. 트랜잭션 밖에서 지연 로딩을 했다.
3. 목록 1번 + 글쓴이 20번 = 21번 (N+1).
4. `join` 은 조건·조회에만 쓰고 연관 엔티티를 채우지 않는다. `join fetch` 는 JOIN 한 연관 엔티티를 **함께 채워** 지연 로딩이 필요 없게 한다.
5. 행이 자식 수만큼 늘어나 DB 에서 쪽을 나눌 수 없어, Hibernate 가 모든 행을 메모리로 읽어 나눈다(느리고 위험). 대신 `default_batch_fetch_size` 를 쓴다.

실습 4: EAGER 면 `findById` 때 회원까지 함께 읽어서(JOIN 또는 SELECT 두 번) `getAuthor()` 의 클래스가 프록시가 아니라 `Member` 가 되고, getName() 때는 SQL 이 나가지 않는다.

## 8장

1. 트랜잭션이 끝난 뒤 지연 로딩을 건드려 `LazyInitializationException` 이 날 수 있다. 엔티티의 모든 필드(내부 구조, 연관 객체)가 화면·JSON 으로 드러나고, 엔티티를 고치면 화면·API 도 바뀐다.
2. 서비스의 `@Transactional` 메서드 안에서 엔티티를 찾아 값을 바꿨으므로, 메서드가 끝날 때 변경 감지가 UPDATE 를 만든다.
3. 목록 1번 + 글쓴이마다 1번(최대 10번) = 최대 11번. `join fetch`(또는 `@EntityGraph`)로 함께 읽거나, `default_batch_fetch_size` 로 IN 한 번에 모아 읽는다.
4. 테이블이 정말 있는지(psql `\dt jpa_lab.*`), `ddl-auto` 설정, `default_schema`, 접속한 DB 이름(`board`)과 포트(5435)가 맞는지.
