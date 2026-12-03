package com.example.hello.di;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Calculator 를 "주입받아" 쓰는 서비스 (2장).
 * @Service 도 @Component 와 같은 일을 한다. 이름으로 "업무 로직을 담당한다" 는 역할을 드러낸다.
 * (@Controller, @Service, @Repository 모두 속에는 @Component 가 들어 있다)
 */
@Service
public class ReportService {

    private final Calculator calculator; // final: 한 번 받은 뒤에는 바뀌지 않는다 (생성자에서 꼭 받아야 한다)
    private final String title;          // 보고서 제목 (설정 파일에서 읽는다)

    // 생성자 주입: 스프링이 이 생성자를 호출하면서 보관해 둔 Calculator 빈을 넣어 준다.
    // @Value: application.yml 의 app.report-title 값을 넣어 준다 (설정이 없으면 : 뒤의 기본값)
    public ReportService(Calculator calculator, @Value("${app.report-title:성적 보고서}") String title) {
        this.calculator = calculator;
        this.title = title;
    }

    // 점수 목록으로 한 줄짜리 보고서를 만든다
    public String makeReport(List<Integer> scores) {
        // "...".formatted(값들): %s 글자, %d 정수, %.1f 소수 한 자리 자리에 차례로 값을 넣는다
        return "%s - 학생 %d명, 합계 %d점, 평균 %.1f점".formatted(
                title, scores.size(), calculator.sum(scores), calculator.average(scores));
    }
}
