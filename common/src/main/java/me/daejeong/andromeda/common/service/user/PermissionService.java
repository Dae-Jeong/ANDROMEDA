package me.daejeong.andromeda.common.service.user;

import java.util.List;
import me.daejeong.andromeda.common.dto.user.PermissionInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 권한 서비스 */
public interface PermissionService {

  /** 권한 목록 조회 */
  List<PermissionInfo> getPermissions(ServiceContext context);

  /** 도메인별 권한 조회 */
  List<PermissionInfo> getPermissionsByDomain(String domain, ServiceContext context);
}
