package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/** 고객 검색 조건 DTO */
@Builder
public record CustomerSearchCriteria(
    /* 고객명 (LIKE 검색) */
    String name,

    /* 고객 코드 (LIKE 검색) */
    String code,

    /* 사업자등록번호 */
    String businessNumber,

    /* 담당자 이름 */
    String contactName,

    /* 활성 여부 */
    Boolean active) {}
