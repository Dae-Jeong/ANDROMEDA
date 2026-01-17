package me.daejeong.andromeda.common.dto.partner;

import lombok.Builder;

/**
 * 공급사 수정 커맨드
 *
 * @param name 공급사 이름
 * @param businessRegistrationNumber 사업자 등록번호
 * @param contactName 담당자 이름
 * @param contactEmail 담당자 이메일
 * @param contactPhone 담당자 전화번호
 * @param address 주소
 * @param notes 비고
 * @param active 활성 여부
 */
@Builder
public record UpdateSupplierCommand(
    String name,
    String businessRegistrationNumber,
    String contactName,
    String contactEmail,
    String contactPhone,
    String address,
    String notes,
    Boolean active) {}
