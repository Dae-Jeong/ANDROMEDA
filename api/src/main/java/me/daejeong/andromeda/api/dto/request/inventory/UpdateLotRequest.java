package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Builder;

/* LOT 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateLotRequest(
    /* 유통기한 */
    LocalDate expirationDate,

    /* 메모 */
    @Size(max = 1000, message = "메모는 1000자를 초과할 수 없습니다") String notes,

    /* 활성 여부 */
    Boolean active) {}
