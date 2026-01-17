package me.daejeong.andromeda.common.dto.inventory;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 로케이션 정보
 *
 * @param id 로케이션 ID
 * @param warehouseId 창고 ID
 * @param warehouseName 창고 이름
 * @param code 로케이션 코드
 * @param name 로케이션 이름
 * @param zone Zone
 * @param aisle Aisle
 * @param rack Rack
 * @param level Level
 * @param locationType 로케이션 타입
 * @param description 설명
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record LocationInfo(
    Long id,
    Long warehouseId,
    String warehouseName,
    String code,
    String name,
    String zone,
    String aisle,
    String rack,
    String level,
    String locationType,
    String description,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
