package com.example.hello.di;

import java.util.List;

import org.springframework.stereotype.Component;

/**
 * 스프링이 만들어 관리하는 객체(빈)의 예 (2장).
 * @Component 를 붙이면 스프링이 시작할 때 new Calculator() 를 "한 번" 해서 보관해 둔다.
 * 우리는 new 하지 않고, 필요한 곳에서 달라고(주입) 하기만 한다.
 * 빈의 이름은 클래스 이름의 첫 글자를 소문자로 바꾼 "calculator" 가 된다.
 */
@Component
public class Calculator {

    // 점수 목록의 합계. 예) [88, 95, 72, 91] → 346
    public int sum(List<Integer> numbers) {
        // stream(): 목록을 하나씩 흘려보내며 처리. mapToInt: Integer → int, sum(): 모두 더하기
        return numbers.stream().mapToInt(Integer::intValue).sum();
    }

    // 점수 목록의 평균. 빈 목록이면 0 으로 나누는 오류를 피하려고 0 을 돌려준다
    public double average(List<Integer> numbers) {
        // (double) 로 바꿔서 나눠야 소수점까지 나온다 (int / int 는 몫만 남는다)
        return numbers.isEmpty() ? 0 : (double) sum(numbers) / numbers.size();
    }
}
