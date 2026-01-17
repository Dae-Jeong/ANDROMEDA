package me.daejeong.andromeda.api.service.user;

import java.util.List;
import me.daejeong.andromeda.api.dto.response.user.PermissionResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 권한 서비스 */
public interface PermissionService {

  /** 권한 목록 조회 */
  List<PermissionResponse> getPermissions(RequestContext context);

  /** 도메인별 권한 조회 */
  List<PermissionResponse> getPermissionsByDomain(String domain, RequestContext context);
}
