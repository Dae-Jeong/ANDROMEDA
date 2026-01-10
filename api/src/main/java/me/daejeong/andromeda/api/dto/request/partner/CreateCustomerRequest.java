package me.daejeong.andromeda.api.dto.request.partner;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidBusinessNumber;
import me.daejeong.andromeda.common.validation.annotation.ValidEmail;
import me.daejeong.andromeda.common.validation.annotation.ValidPhone;

/* 고객 생성 요청 DTO */
@Builder
public record CreateCustomerRequest(
    /* 고객 코드 (유일값) */
    @NotBlank(message = "고객 코드는 필수입니다") @Size(max = 50, message = "고객 코드는 50자를 초과할 수 없습니다")
        String code,

    /* 고객 이름 */
    @NotBlank(message = "고객 이름은 필수입니다") @Size(max = 200, message = "고객 이름은 200자를 초과할 수 없습니다")
        String name,

    /* 고객 유형 (예: CORPORATE, INDIVIDUAL) */
    @NotBlank(message = "고객 유형은 필수입니다") @Size(max = 20, message = "고객 유형은 20자를 초과할 수 없습니다")
        String customerType,

    /* 사업자 등록번호 (법인 고객의 경우, 선택) */
    @ValidBusinessNumber String businessRegistrationNumber,

    /* 담당자 이름 (선택) */
    @Size(max = 100, message = "담당자 이름은 100자를 초과할 수 없습니다") String contactName,

    /* 담당자 이메일 (선택) */
    @ValidEmail @Size(max = 255, message = "이메일은 255자를 초과할 수 없습니다") String contactEmail,

    /* 담당자 전화번호 (선택) */
    @ValidPhone String contactPhone,

    /* 배송 주소 (선택) */
    @Size(max = 500, message = "배송 주소는 500자를 초과할 수 없습니다") String shippingAddress,

    /* 청구 주소 (선택) */
    @Size(max = 500, message = "청구 주소는 500자를 초과할 수 없습니다") String billingAddress,

    /* 비고 (선택) */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
