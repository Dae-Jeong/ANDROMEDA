package me.daejeong.andromeda.common.dto.partner;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 고객 정보
 *
 * @param id 고객 ID
 * @param code 고객 코드
 * @param name 고객 이름
 * @param customerType 고객 유형 (CORPORATE, INDIVIDUAL)
 * @param businessRegistrationNumber 사업자 등록번호
 * @param contactName 담당자 이름
 * @param contactEmail 담당자 이메일
 * @param contactPhone 담당자 전화번호
 * @param shippingAddress 배송 주소
 * @param billingAddress 청구 주소
 * @param notes 비고
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record CustomerInfo(
    Long id,
    String code,
    String name,
    String customerType,
    String businessRegistrationNumber,
    String contactName,
    String contactEmail,
    String contactPhone,
    String shippingAddress,
    String billingAddress,
    String notes,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
