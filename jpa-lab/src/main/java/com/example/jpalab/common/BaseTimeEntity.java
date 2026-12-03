package com.example.jpalab.common;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;

/**
 * 만든 시각·고친 시각을 여러 엔티티가 함께 쓰도록 뽑아 둔 부모 클래스 (JPA 교안 2장).
 *
 * @MappedSuperclass : 이 클래스는 테이블이 되지 않는다. 물려받은 엔티티(Member, Post)의 테이블에 열만 더해 준다.
 * @EntityListeners(AuditingEntityListener.class) : 저장·수정 직전에 스프링이 시각을 채워 준다.
 *                                                    (JpaLabApplication 의 @EnableJpaAuditing 이 켜져 있어야 한다)
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

    @CreatedDate                                   // 처음 저장(INSERT)할 때의 시각
    @Column(nullable = false, updatable = false)   // updatable = false: UPDATE 문에 이 열을 넣지 않는다
    private LocalDateTime createdAt;

    @LastModifiedDate                              // 고칠(UPDATE) 때마다 바뀌는 시각
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
