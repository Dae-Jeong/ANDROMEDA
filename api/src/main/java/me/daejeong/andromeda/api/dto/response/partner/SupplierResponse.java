package me.daejeong.andromeda.api.dto.response.partner;

import java.time.LocalDateTime;
import lombok.Builder;

/* 공급사 응답 DTO */
@Builder
public record SupplierResponse(
    /* 공급사 ID */
    Long id,

    /* 공급사 코드 */
    String code,

    /* 공급사 이름 */
    String name,

    /* 사업자 등록번호 */
    String businessRegistrationNumber,

    /* 담당자 이름 */
    String contactName,

    /* 담당자 이메일 */
    String contactEmail,

    /* 담당자 전화번호 */
    String contactPhone,

    /* 주소 */
    String address,

    /* 비고 */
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
