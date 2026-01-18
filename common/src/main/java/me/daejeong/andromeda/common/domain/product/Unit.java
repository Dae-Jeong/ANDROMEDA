package me.daejeong.andromeda.common.domain.product;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 단위 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Unit {

  /** 단위 코드 (PK) */
  @Id
  @Column(length = 20)
  private String code;

  /** 단위 이름 */
  @Column(nullable = false)
  private String name;

  /** 소수점 허용 여부 */
  @Column(nullable = false)
  private Boolean allowDecimal = false;

  /** 설명 */
  private String description;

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
  public Unit(String code, String name, Boolean allowDecimal, String description, Long createdBy) {
    this.code = code;
    this.name = name;
    this.allowDecimal = allowDecimal != null ? allowDecimal : false;
    this.description = description;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(String name, Boolean allowDecimal, String description, Long updatedBy) {
    this.name = name;
    this.allowDecimal = allowDecimal;
    this.description = description;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
