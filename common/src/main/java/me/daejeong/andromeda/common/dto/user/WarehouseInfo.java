package me.daejeong.andromeda.common.dto.user;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 창고 정보 (User 도메인 용)
 *
 * @param id 창고 ID
 * @param code 창고 코드
 * @param name 창고 이름
 * @param address 창고 주소
 * @param description 창고 설명
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record WarehouseInfo(
    Long id,
    String code,
    String name,
    String address,
    String description,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
