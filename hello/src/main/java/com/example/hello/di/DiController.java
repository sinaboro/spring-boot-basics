package com.example.hello.di;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 주입이 이어지는 모습: DiController ← ReportService ← Calculator (2장).
 * 어느 클래스에도 new 가 없다. 객체를 만들고 이어 주는 일은 스프링(컨테이너)이 한다.
 * 스프링이 만드는 순서: Calculator → ReportService(Calculator 를 넣어서) → DiController(ReportService 를 넣어서)
 */
@RestController
public class DiController {

    private final ReportService reportService;   // 일을 맡길 서비스. 직접 만들지 않고 받는다

    public DiController(ReportService reportService) { // 생성자가 하나면 @Autowired 를 쓰지 않아도 된다
        this.reportService = reportService;
    }

    // http://localhost:8080/di/report → "1반 성적 보고서 - 학생 4명, ..." 글자 응답
    @GetMapping("/di/report")
    public String report() {
        return reportService.makeReport(List.of(88, 95, 72, 91));   // List.of: 바꿀 수 없는 목록을 바로 만든다
    }
}
