package me.daejeong.andromeda.common.domain.inventory;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 로케이션 (창고 내 위치) */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Location {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 창고 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "warehouse_id", nullable = false)
  private Warehouse warehouse;

  /** 로케이션 코드 */
  @Column(nullable = false)
  private String code;

  /** 로케이션 이름 */
  private String name;

  /** Zone */
  private String zone;

  /** Aisle (통로) */
  private String aisle;

  /** Rack (선반) */
  private String rack;

  /** Level (층) */
  private String level;

  /** 로케이션 타입 (STORAGE, RECEIVING, SHIPPING, STAGING 등) */
  @Column(nullable = false)
  private String locationType;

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
  public Location(
      Warehouse warehouse,
      String code,
      String name,
      String zone,
      String aisle,
      String rack,
      String level,
      String locationType,
      String description,
      Long createdBy) {
    this.warehouse = warehouse;
    this.code = code;
    this.name = name;
    this.zone = zone;
    this.aisle = aisle;
    this.rack = rack;
    this.level = level;
    this.locationType = locationType;
    this.description = description;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(
      String name,
      String zone,
      String aisle,
      String rack,
      String level,
      String locationType,
      String description,
      Long updatedBy) {
    this.name = name;
    this.zone = zone;
    this.aisle = aisle;
    this.rack = rack;
    this.level = level;
    this.locationType = locationType;
    this.description = description;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
