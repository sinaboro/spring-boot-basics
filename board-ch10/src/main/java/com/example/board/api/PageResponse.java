package com.example.board.api;

import java.util.List;

import org.springframework.data.domain.Page;

/**
 * 목록 API 의 응답 모양 (9장). Page 객체를 그대로 JSON 으로 내보내면 필요 없는 값이 많고
 * 모양이 버전에 따라 바뀔 수 있어서, 필요한 값만 골라 담는다.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
