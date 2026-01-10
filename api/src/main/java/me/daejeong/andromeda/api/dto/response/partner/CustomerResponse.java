package me.daejeong.andromeda.api.dto.response.partner;

import java.time.LocalDateTime;
import lombok.Builder;

/* 고객 응답 DTO */
@Builder
public record CustomerResponse(
    /* 고객 ID */
    Long id,

    /* 고객 코드 */
    String code,

    /* 고객 이름 */
    String name,

    /* 고객 유형 (CORPORATE, INDIVIDUAL) */
    String customerType,

    /* 사업자 등록번호 */
    String businessRegistrationNumber,

    /* 담당자 이름 */
    String contactName,

    /* 담당자 이메일 */
    String contactEmail,

    /* 담당자 전화번호 */
    String contactPhone,

    /* 배송 주소 */
    String shippingAddress,

    /* 청구 주소 */
    String billingAddress,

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
