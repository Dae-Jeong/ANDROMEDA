package me.daejeong.andromeda.api.dto.response.partner;

import java.time.LocalDateTime;
import lombok.Builder;

/* 고객 변경 이력 응답 DTO */
@Builder
public record CustomerHistoryResponse(
    /* 이력 ID */
    Long id,

    /* 고객 ID */
    Long customerId,

    /* 고객 코드 */
    String customerCode,

    /* 고객 이름 */
    String customerName,

    /* 고객 유형 */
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

    /* 유효 시작일 */
    LocalDateTime validFrom,

    /* 유효 종료일 (null이면 현재 유효) */
    LocalDateTime validTo,

    /* 변경 사유 */
    String changeReason,

    /* 변경자 ID */
    Long changedBy,

    /* 변경자 이름 */
    String changedByName) {}
