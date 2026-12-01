# 부록 B. 어노테이션 한눈에 보기

## 빈과 설정 (1·2장)

| 어노테이션 | 붙이는 곳 | 뜻 |
|---|---|---|
| `@SpringBootApplication` | 시작 클래스 | 이 패키지 아래의 빈 찾기 + 자동 설정 |
| `@Component` | 클래스 | 빈으로 등록 |
| `@Service` / `@Repository` | 클래스 | 역할을 드러내는 `@Component` |
| `@Configuration` + `@Bean` | 클래스 + 메서드 | 메서드가 돌려준 객체를 빈으로 |
| `@Value("${이름:기본값}")` | 생성자 매개변수 | `application.yml` 의 값 넣기 |
| `@Autowired` | 생성자·필드 | 주입 (생성자가 하나면 생략) |

## 웹 (1·3·4·7장)

| 어노테이션 | 뜻 |
|---|---|
| `@RestController` | 돌려준 값이 응답 본문 (JSON) |
| `@Controller` | 돌려준 문자열이 템플릿 이름 |
| `@RequestMapping("/api/posts")` | 클래스의 모든 주소 앞에 붙는 경로 |
| `@GetMapping` `@PostMapping` `@PutMapping` `@DeleteMapping` | HTTP 메서드 + 주소 |
| `@PathVariable` | 주소의 `{id}` |
| `@RequestParam` | `?이름=값`, 폼 입력 하나 (`required = false` 로 없어도 되게) |
| `@RequestBody` | JSON 본문 → 객체 |
| `@ModelAttribute` | 폼 입력 여러 개 → 객체 (setter 로 채움) |
| `@PageableDefault(size, sort, direction)` | `Pageable` 의 기본값 |

## 검증과 예외 (8·9장)

| 어노테이션 | 뜻 |
|---|---|
| `@Valid` | 이 매개변수를 검증 (`BindingResult` 는 바로 뒤에) |
| `@NotBlank` `@NotEmpty` `@NotNull` | 비어 있으면 안 됨 |
| `@Size(min, max)` `@Min` `@Max` | 길이 / 숫자 범위 |
| `@Pattern(regexp)` `@Email` | 모양 |
| `@ControllerAdvice` / `@RestControllerAdvice` | 여러 컨트롤러의 공통 처리 (HTML / JSON) |
| `@ExceptionHandler(예외.class)` | 그 예외를 받아 응답 만들기 |
| `@ResponseStatus(HttpStatus.NOT_FOUND)` | 응답 상태 코드 |

## JPA (5·6·10장)

| 어노테이션 | 뜻 |
|---|---|
| `@Entity` / `@Table(name)` | 테이블과 짝인 클래스 / 테이블 이름 |
| `@Id` + `@GeneratedValue(strategy = IDENTITY)` | 기본 키, DB 가 번호 매김 |
| `@Column(nullable, length, unique, updatable)` | 열의 제약 |
| `@ManyToOne(fetch = LAZY)` + `@JoinColumn(name)` | 다대일 관계, 외래 키 열 |
| `@PrePersist` / `@PreUpdate` | 저장 / 수정 직전에 실행 |
| `@Transactional` (`readOnly = true`) | 트랜잭션 (읽기 전용) |
| `@EntityGraph(attributePaths)` | 관계를 JOIN 으로 함께 읽기 |

## 테스트 (9·10장)

| 어노테이션 | 뜻 |
|---|---|
| `@Test` | 테스트 메서드 |
| `@BeforeEach` | 테스트마다 먼저 실행 |
| `@SpringBootTest` | 애플리케이션 전체를 띄워 테스트 |
| `@AutoConfigureMockMvc` | `MockMvc` 준비 |
| `@DataJpaTest` | JPA 부분만 띄워 테스트 |
| `@Transactional` (테스트) | 테스트마다 끝나면 되돌리기 |

## Thymeleaf (4·7·8장)

| 문법 | 뜻 |
|---|---|
| `${값}` / `*{필드}` | Model 의 값 / `th:object` 객체의 필드 |
| `@{/주소/{id}(id=${x}, page=1)}` | 주소 만들기 (`/주소/3?page=1`) |
| `th:text` `th:value` `th:href` `th:action` | 글 / 값 / 링크 / 폼 주소 |
| `th:each="x : ${목록}"` | 되풀이 |
| `th:if` `th:unless` | 조건 |
| `th:object` `th:field` `th:errors` `th:errorclass` | 폼 연결, 칸 연결, 오류 메시지, 오류일 때 class |
| `th:fragment` / `th:replace="~{파일 :: 조각}"` | 조각 만들기 / 끼우기 |
| `th:block` | 태그 없이 묶기 |
| `${조건} ? 'a' : 'b'`, `${값} ?: '기본'` | 삼항, 값이 없을 때 기본값 |
| `#numbers` `#lists` `#temporals` `#fields` | 숫자, 목록, 날짜, 폼 오류 도움 기능 |
