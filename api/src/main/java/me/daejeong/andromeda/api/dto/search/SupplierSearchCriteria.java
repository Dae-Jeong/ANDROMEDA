package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/** 공급사 검색 조건 DTO */
@Builder
public record SupplierSearchCriteria(
    /* 공급사명 (LIKE 검색) */
    String name,

    /* 공급사 코드 (LIKE 검색) */
    String code,

    /* 사업자등록번호 */
    String businessNumber,

    /* 담당자 이름 */
    String contactName,

    /* 활성 여부 */
    Boolean active) {}
