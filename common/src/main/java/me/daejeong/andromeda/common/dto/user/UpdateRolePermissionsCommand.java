package me.daejeong.andromeda.common.dto.user;

import java.util.List;
import lombok.Builder;

/**
 * 역할 권한 수정 커맨드
 *
 * @param permissions 권한 코드 목록
 */
@Builder
public record UpdateRolePermissionsCommand(List<String> permissions) {}
