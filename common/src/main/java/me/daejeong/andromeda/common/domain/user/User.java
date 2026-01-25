package me.daejeong.andromeda.common.domain.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 사용자 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 로그인 ID */
  @Column(nullable = false, unique = true)
  private String loginId;

  /** 비밀번호 (암호화) */
  @Column(nullable = false)
  private String password;

  /** 사용자 이름 */
  @Column(nullable = false)
  private String name;

  /** 이메일 */
  @Column(nullable = false)
  private String email;

  /** 전화번호 */
  private String phone;

  /** 부서 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id")
  private Department department;

  /** 역할 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "role_id")
  private Role role;

  /** 접근 가능한 창고 목록 */
  @ManyToMany
  @JoinTable(
      name = "user_warehouse",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "warehouse_id"))
  private List<me.daejeong.andromeda.common.domain.inventory.Warehouse> warehouses =
      new ArrayList<>();

  /** 활성 여부 */
  @Column(nullable = false)
  private Boolean active = true;

  /** 마지막 로그인 시각 */
  private LocalDateTime lastLoginAt;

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
  public User(
      String loginId,
      String password,
      String name,
      String email,
      String phone,
      Department department,
      Role role,
      Long createdBy) {
    this.loginId = loginId;
    this.password = password;
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.department = department;
    this.role = role;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void recordLogin() {
    this.lastLoginAt = LocalDateTime.now();
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }

  public void activate(Long updatedBy) {
    this.active = true;
    this.updatedBy = updatedBy;
  }

  public void changePassword(String newPassword, Long updatedBy) {
    this.password = newPassword;
    this.updatedBy = updatedBy;
  }

  public void changeRole(Role newRole, Long updatedBy) {
    this.role = newRole;
    this.updatedBy = updatedBy;
  }

  public void update(
      String name, String email, String phone, Department department, Long updatedBy) {
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.department = department;
    this.updatedBy = updatedBy;
  }
}
