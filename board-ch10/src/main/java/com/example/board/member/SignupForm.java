package com.example.board.member;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 회원 가입 화면의 입력 칸과 검증 규칙 (10장). */
public class SignupForm {

    @NotBlank(message = "아이디를 쓰세요.")
    @Pattern(regexp = "[a-z0-9]{4,20}", message = "아이디는 영어 소문자와 숫자 4~20자입니다.")   // 정규 표현식
    private String username;

    @NotBlank(message = "비밀번호를 쓰세요.")
    @Size(min = 4, max = 50, message = "비밀번호는 4~50자입니다.")
    private String password;

    @NotBlank(message = "이름을 쓰세요.")
    @Size(max = 30, message = "이름은 30자까지 쓸 수 있습니다.")
    private String name;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
