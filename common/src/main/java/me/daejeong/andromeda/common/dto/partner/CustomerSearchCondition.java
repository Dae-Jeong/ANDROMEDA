package me.daejeong.andromeda.common.dto.partner;

import lombok.Builder;

/**
 * 고객 검색 조건
 *
 * @param name 고객명 (LIKE 검색)
 * @param code 고객 코드 (LIKE 검색)
 * @param businessNumber 사업자등록번호
 * @param contactName 담당자 이름
 * @param active 활성 여부
 */
@Builder
public record CustomerSearchCondition(
    String name, String code, String businessNumber, String contactName, Boolean active) {}
