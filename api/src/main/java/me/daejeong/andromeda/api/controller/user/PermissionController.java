package me.daejeong.andromeda.api.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.user.PermissionDocs;
import me.daejeong.andromeda.api.dto.response.user.PermissionResponse;
import me.daejeong.andromeda.api.mapper.user.UserMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.user.PermissionService;
import org.springframework.http.ResponseEntity;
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
@Tag(name = "권한", description = "전체 권한 목록 조회")
public class PermissionController {

  private final PermissionService permissionService;
  private final UserMapper userMapper;

  /**
   * 전체 권한 목록 조회
   *
   * @param context 요청 컨텍스트
   * @return 전체 권한 목록 (도메인별 그룹화)
   */
  @ApiDocs(PermissionDocs.GetPermissions.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<PermissionResponse>>> getPermissions(
      @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    var permissions = permissionService.getPermissions(serviceContext);
    return ApiResponse.ok(userMapper.toPermissionResponseList(permissions));
  }
}
