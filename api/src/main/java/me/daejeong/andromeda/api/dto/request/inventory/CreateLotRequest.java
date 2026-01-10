package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Builder;

/* LOT 생성 요청 DTO */
@Builder
public record CreateLotRequest(
    /* 제품 ID */
    @NotNull(message = "제품 ID는 필수입니다") Long productId,

    /* LOT 번호 */
    @NotBlank(message = "LOT 번호는 필수입니다") @Size(max = 100, message = "LOT 번호는 100자를 초과할 수 없습니다")
        String lotNumber,

    /* 제조일 (FIFO 정렬 기준) */
    @NotNull(message = "제조일은 필수입니다") LocalDate manufactureDate,

    /* 유통기한 */
    LocalDate expirationDate,

    /* 공급사 ID */
    Long supplierId,

    /* 메모 */
    @Size(max = 1000, message = "메모는 1000자를 초과할 수 없습니다") String notes) {}
