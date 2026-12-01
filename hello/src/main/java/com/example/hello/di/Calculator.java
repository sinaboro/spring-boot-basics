package com.example.hello.di;

import java.util.List;

import org.springframework.stereotype.Component;

/**
 * 스프링이 만들어 관리하는 객체(빈)의 예 (2장).
 * @Component 를 붙이면 스프링이 시작할 때 new Calculator() 를 "한 번" 해서 보관해 둔다.
 * 우리는 new 하지 않고, 필요한 곳에서 달라고(주입) 하기만 한다.
 */
@Component
public class Calculator {

    public int sum(List<Integer> numbers) {
        return numbers.stream().mapToInt(Integer::intValue).sum();
    }

    public double average(List<Integer> numbers) {
        return numbers.isEmpty() ? 0 : (double) sum(numbers) / numbers.size();
    }
}
