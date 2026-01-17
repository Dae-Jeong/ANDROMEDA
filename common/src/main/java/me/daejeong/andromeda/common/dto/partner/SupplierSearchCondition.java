package me.daejeong.andromeda.common.dto.partner;

import lombok.Builder;

/**
 * 공급사 검색 조건
 *
 * @param name 공급사명 (LIKE 검색)
 * @param code 공급사 코드 (LIKE 검색)
 * @param businessNumber 사업자등록번호
 * @param contactName 담당자 이름
 * @param active 활성 여부
 */
@Builder
public record SupplierSearchCondition(
    String name, String code, String businessNumber, String contactName, Boolean active) {}
