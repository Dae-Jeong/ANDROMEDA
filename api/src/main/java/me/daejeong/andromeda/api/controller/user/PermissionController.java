package me.daejeong.andromeda.api.controller.user;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.response.user.PermissionResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 권한 관리 API
 *
 * <p>전체 권한 목록 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {

  // private final PermissionService permissionService;

  /**
   * 전체 권한 목록 조회
   *
   * @param context 요청 컨텍스트
   * @return 전체 권한 목록 (도메인별 그룹화)
   */
  @GetMapping
  public ApiResponse<List<PermissionResponse>> getPermissions(@Context RequestContext context) {
    // TODO: PermissionService 구현 후 연결
    throw new UnsupportedOperationException("PermissionService 구현 필요");
  }
}
