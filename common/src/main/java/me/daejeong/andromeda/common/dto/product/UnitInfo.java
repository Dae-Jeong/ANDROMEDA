package me.daejeong.andromeda.common.dto.product;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 단위 정보
 *
 * @param code 단위 코드
 * @param name 단위 이름
 * @param allowDecimal 소수점 허용 여부
 * @param description 설명
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record UnitInfo(
    String code,
    String name,
    Boolean allowDecimal,
    String description,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
