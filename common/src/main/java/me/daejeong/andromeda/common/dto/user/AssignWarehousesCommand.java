package me.daejeong.andromeda.common.dto.user;

import java.util.List;
import lombok.Builder;

/**
 * 창고 할당 커맨드
 *
 * @param warehouseIds 할당할 창고 ID 목록
 */
@Builder
public record AssignWarehousesCommand(List<Long> warehouseIds) {}
