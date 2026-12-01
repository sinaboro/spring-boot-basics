package com.example.board.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * 보안 설정 (10장). 누가 어느 주소에 들어갈 수 있는지, 로그인은 어떻게 하는지 정한다.
 * @Configuration + @Bean: 메서드가 돌려준 객체를 빈으로 등록한다 (2장).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1) 주소별 권한. 위에서부터 차례로 맞춰 보고, 처음 맞는 규칙을 쓴다
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/posts", "/posts/{id:\\d+}").permitAll()        // 목록·읽기는 누구나 ({id:\d+} = 숫자만)
                .requestMatchers("/signup", "/login", "/css/**", "/error").permitAll()  // 가입·로그인 화면, CSS, 오류 화면
                .requestMatchers("/docs/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/posts/**").permitAll()          // API 읽기도 누구나
                .anyRequest().authenticated())                                          // 나머지(글쓰기·고치기·지우기)는 로그인해야
            // 2) 화면 로그인: 우리가 만든 /login 화면을 쓰고, 성공하면 글 목록으로
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/posts")
                .permitAll())
            // 3) 로그아웃: POST /logout 을 받으면 로그아웃하고 글 목록으로
            .logout(logout -> logout.logoutSuccessUrl("/posts"))
            // 4) API 는 curl 같은 프로그램이 쓰므로 HTTP Basic 인증(요청마다 아이디:비밀번호)도 받는다
            .httpBasic(Customizer.withDefaults())
            // 5) 로그인 안 한 채 API 를 부르면 로그인 화면으로 보내지 말고 401 만 돌려준다
            .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                PathPatternRequestMatcher.withDefaults().matcher("/api/**")))
            // 6) CSRF 보호: 화면의 폼에는 Thymeleaf 가 비밀 값을 자동으로 넣어 준다. 쿠키를 쓰지 않는 API 는 뺀다
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));
        return http.build();
    }

    // 비밀번호를 해시로 바꾸고 비교하는 도구. MemberService(가입)와 Security(로그인)가 함께 쓴다
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
