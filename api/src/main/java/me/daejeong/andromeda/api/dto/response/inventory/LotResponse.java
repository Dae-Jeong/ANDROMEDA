package me.daejeong.andromeda.api.dto.response.inventory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Builder;

/* LOT 응답 DTO */
@Builder
public record LotResponse(
    /* LOT ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* LOT 번호 */
    String lotNumber,

    /* 제조일 */
    LocalDate manufactureDate,

    /* 유통기한 */
    LocalDate expirationDate,

    /* 공급사 ID */
    Long supplierId,

    /* 공급사 이름 */
    String supplierName,

    /* 메모 */
    String notes,

    /* 활성 여부 */
    Boolean active,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
