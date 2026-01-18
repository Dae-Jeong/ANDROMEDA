package me.daejeong.andromeda.common.domain.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 역할 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Role {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 역할 코드 */
  @Column(nullable = false, unique = true)
  private String code;

  /** 역할 이름 */
  @Column(nullable = false)
  private String name;

  /** 설명 */
  private String description;

  /** 역할에 할당된 권한 목록 */
  @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<RolePermission> permissions = new ArrayList<>();

  /** 활성 여부 */
  @Column(nullable = false)
  private Boolean active = true;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** 생성자 ID */
  @Column(updatable = false)
  private Long createdBy;

  /** 수정일시 */
  private LocalDateTime updatedAt;

  /** 수정자 ID */
  private Long updatedBy;

  @Builder
  public Role(String code, String name, String description, Long createdBy) {
    this.code = code;
    this.name = name;
    this.description = description;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(String name, String description, Long updatedBy) {
    this.name = name;
    this.description = description;
    this.updatedBy = updatedBy;
  }

  public void addPermission(Permission permission) {
    RolePermission rolePermission = new RolePermission(this, permission);
    this.permissions.add(rolePermission);
  }

  public void removePermission(Permission permission) {
    this.permissions.removeIf(rp -> rp.getPermission().equals(permission));
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
