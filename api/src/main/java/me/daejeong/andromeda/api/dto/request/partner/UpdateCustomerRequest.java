package me.daejeong.andromeda.api.dto.request.partner;

import jakarta.validation.constraints.Size;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidBusinessNumber;
import me.daejeong.andromeda.common.validation.annotation.ValidEmail;
import me.daejeong.andromeda.common.validation.annotation.ValidPhone;

/* 고객 수정 요청 DTO (부분 수정, history 생성) */
@Builder
public record UpdateCustomerRequest(
    /* 고객 이름 */
    @Size(max = 200, message = "고객 이름은 200자를 초과할 수 없습니다") String name,

    /* 고객 유형 */
    @Size(max = 20, message = "고객 유형은 20자를 초과할 수 없습니다") String customerType,

    /* 사업자 등록번호 */
    @ValidBusinessNumber String businessRegistrationNumber,

    /* 담당자 이름 */
    @Size(max = 100, message = "담당자 이름은 100자를 초과할 수 없습니다") String contactName,

    /* 담당자 이메일 */
    @ValidEmail @Size(max = 255, message = "이메일은 255자를 초과할 수 없습니다") String contactEmail,

    /* 담당자 전화번호 */
    @ValidPhone String contactPhone,

    /* 배송 주소 */
    @Size(max = 500, message = "배송 주소는 500자를 초과할 수 없습니다") String shippingAddress,

    /* 청구 주소 */
    @Size(max = 500, message = "청구 주소는 500자를 초과할 수 없습니다") String billingAddress,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes,

    /* 활성 여부 */
    Boolean active) {}
