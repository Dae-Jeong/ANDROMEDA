package me.daejeong.andromeda.common.service.user.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.user.Permission;
import me.daejeong.andromeda.common.dto.user.PermissionInfo;
import me.daejeong.andromeda.common.repository.user.PermissionRepository;
import me.daejeong.andromeda.common.service.user.PermissionService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 권한 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionServiceImpl implements PermissionService {

  private final PermissionRepository permissionRepository;

  @Override
  public List<PermissionInfo> getPermissions(ServiceContext context) {
    return permissionRepository.findAll().stream().map(this::toInfo).toList();
  }

  @Override
  public List<PermissionInfo> getPermissionsByDomain(String domain, ServiceContext context) {
    return permissionRepository.findByCategory(domain).stream().map(this::toInfo).toList();
  }

  private PermissionInfo toInfo(Permission permission) {
    return PermissionInfo.builder()
        .code(permission.getCode())
        .name(permission.getName())
        .description(permission.getDescription())
        .category(permission.getCategory())
        .build();
  }
}
