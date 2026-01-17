package me.daejeong.andromeda.common.dto.partner;

import lombok.Builder;

/**
 * 고객 수정 커맨드
 *
 * @param name 고객 이름
 * @param customerType 고객 유형
 * @param businessRegistrationNumber 사업자 등록번호
 * @param contactName 담당자 이름
 * @param contactEmail 담당자 이메일
 * @param contactPhone 담당자 전화번호
 * @param shippingAddress 배송 주소
 * @param billingAddress 청구 주소
 * @param notes 비고
 * @param active 활성 여부
 */
@Builder
public record UpdateCustomerCommand(
    String name,
    String customerType,
    String businessRegistrationNumber,
    String contactName,
    String contactEmail,
    String contactPhone,
    String shippingAddress,
    String billingAddress,
    String notes,
    Boolean active) {}
