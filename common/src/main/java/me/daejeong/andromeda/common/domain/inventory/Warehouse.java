package me.daejeong.andromeda.common.domain.inventory;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 창고 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Warehouse {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 창고 코드 */
  @Column(nullable = false, unique = true)
  private String code;

  /** 창고 이름 */
  @Column(nullable = false)
  private String name;

  /** 창고 주소 */
  private String address;

  /** 창고 설명 */
  private String description;

  /** 로케이션 목록 */
  @OneToMany(mappedBy = "warehouse")
  private List<Location> locations = new ArrayList<>();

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
  public Warehouse(String code, String name, String address, String description, Long createdBy) {
    this.code = code;
    this.name = name;
    this.address = address;
    this.description = description;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(String name, String address, String description, Long updatedBy) {
    this.name = name;
    this.address = address;
    this.description = description;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
