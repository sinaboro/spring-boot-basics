package com.example.hello.di;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 주입이 이어지는 모습: DiController ← ReportService ← Calculator (2장).
 * 어느 클래스에도 new 가 없다. 객체를 만들고 이어 주는 일은 스프링(컨테이너)이 한다.
 */
@RestController
public class DiController {

    private final ReportService reportService;

    public DiController(ReportService reportService) { // 생성자가 하나면 @Autowired 를 쓰지 않아도 된다
        this.reportService = reportService;
    }

    @GetMapping("/di/report")
    public String report() {
        return reportService.makeReport(List.of(88, 95, 72, 91));
    }
}
