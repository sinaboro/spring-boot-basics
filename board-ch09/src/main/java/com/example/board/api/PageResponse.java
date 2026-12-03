package com.example.board.api;

import java.util.List;

import org.springframework.data.domain.Page;

/**
 * 목록 API 의 응답 모양 (9장). Page 객체를 그대로 JSON 으로 내보내면 필요 없는 값이 많고
 * 모양이 버전에 따라 바뀔 수 있어서, 필요한 값만 골라 담는다.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    // <T>: 글이든 회원이든 어떤 목록에도 쓸 수 있게 타입을 비워 둔 것 (제네릭). PageResponse<PostResponse> 처럼 쓴다
    // page.getNumber() 는 0 부터 센 쪽 번호
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
