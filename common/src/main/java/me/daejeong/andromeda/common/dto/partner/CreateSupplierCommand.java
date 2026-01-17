package me.daejeong.andromeda.common.dto.partner;

import lombok.Builder;

/**
 * 공급사 생성 커맨드
 *
 * @param code 공급사 코드 (유일값)
 * @param name 공급사 이름
 * @param businessRegistrationNumber 사업자 등록번호
 * @param contactName 담당자 이름
 * @param contactEmail 담당자 이메일
 * @param contactPhone 담당자 전화번호
 * @param address 주소
 * @param notes 비고
 */
@Builder
public record CreateSupplierCommand(
    String code,
    String name,
    String businessRegistrationNumber,
    String contactName,
    String contactEmail,
    String contactPhone,
    String address,
    String notes) {}
