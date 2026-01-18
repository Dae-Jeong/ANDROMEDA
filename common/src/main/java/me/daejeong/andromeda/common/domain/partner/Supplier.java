package me.daejeong.andromeda.common.domain.partner;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공급사 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Supplier {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 공급사 코드 */
  @Column(nullable = false, unique = true)
  private String code;

  /** 공급사 이름 */
  @Column(nullable = false)
  private String name;

  /** 사업자 등록번호 */
  private String businessRegistrationNumber;

  /** 담당자 이름 */
  private String contactName;

  /** 담당자 이메일 */
  private String contactEmail;

  /** 담당자 전화번호 */
  private String contactPhone;

  /** 주소 */
  private String address;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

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
  public Supplier(
      String code,
      String name,
      String businessRegistrationNumber,
      String contactName,
      String contactEmail,
      String contactPhone,
      String address,
      String notes,
      Long createdBy) {
    this.code = code;
    this.name = name;
    this.businessRegistrationNumber = businessRegistrationNumber;
    this.contactName = contactName;
    this.contactEmail = contactEmail;
    this.contactPhone = contactPhone;
    this.address = address;
    this.notes = notes;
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
      String businessRegistrationNumber,
      String contactName,
      String contactEmail,
      String contactPhone,
      String address,
      String notes,
      Long updatedBy) {
    this.name = name;
    this.businessRegistrationNumber = businessRegistrationNumber;
    this.contactName = contactName;
    this.contactEmail = contactEmail;
    this.contactPhone = contactPhone;
    this.address = address;
    this.notes = notes;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }

  public void activate(Long updatedBy) {
    this.active = true;
    this.updatedBy = updatedBy;
  }
}
