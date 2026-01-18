package me.daejeong.andromeda.common.domain.user;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 역할-권한 매핑 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RolePermission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 역할 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "role_id", nullable = false)
  private Role role;

  /** 권한 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "permission_code", nullable = false)
  private Permission permission;

  public RolePermission(Role role, Permission permission) {
    this.role = role;
    this.permission = permission;
  }
}
