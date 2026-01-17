package me.daejeong.andromeda.common.dto.partner;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 공급사 변경 이력 정보
 *
 * @param id 이력 ID
 * @param supplierId 공급사 ID
 * @param supplierCode 공급사 코드
 * @param supplierName 공급사 이름
 * @param businessRegistrationNumber 사업자 등록번호
 * @param contactName 담당자 이름
 * @param contactEmail 담당자 이메일
 * @param contactPhone 담당자 전화번호
 * @param address 주소
 * @param notes 비고
 * @param validFrom 유효 시작일
 * @param validTo 유효 종료일 (null이면 현재 유효)
 * @param changeReason 변경 사유
 * @param changedBy 변경자 ID
 * @param changedByName 변경자 이름
 */
@Builder
public record SupplierHistoryInfo(
    Long id,
    Long supplierId,
    String supplierCode,
    String supplierName,
    String businessRegistrationNumber,
    String contactName,
    String contactEmail,
    String contactPhone,
    String address,
    String notes,
    LocalDateTime validFrom,
    LocalDateTime validTo,
    String changeReason,
    Long changedBy,
    String changedByName) {}
