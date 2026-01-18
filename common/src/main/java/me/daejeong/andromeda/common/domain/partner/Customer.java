package me.daejeong.andromeda.common.domain.partner;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 고객 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 고객 코드 */
  @Column(nullable = false, unique = true)
  private String code;

  /** 고객 이름 */
  @Column(nullable = false)
  private String name;

  /** 고객 유형 (CORPORATE, INDIVIDUAL) */
  @Column(nullable = false)
  private String customerType;

  /** 사업자 등록번호 */
  private String businessRegistrationNumber;

  /** 담당자 이름 */
  private String contactName;

  /** 담당자 이메일 */
  private String contactEmail;

  /** 담당자 전화번호 */
  private String contactPhone;

  /** 배송 주소 */
  @Column(columnDefinition = "TEXT")
  private String shippingAddress;

  /** 청구 주소 */
  @Column(columnDefinition = "TEXT")
  private String billingAddress;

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
  public Customer(
      String code,
      String name,
      String customerType,
      String businessRegistrationNumber,
      String contactName,
      String contactEmail,
      String contactPhone,
      String shippingAddress,
      String billingAddress,
      String notes,
      Long createdBy) {
    this.code = code;
    this.name = name;
    this.customerType = customerType;
    this.businessRegistrationNumber = businessRegistrationNumber;
    this.contactName = contactName;
    this.contactEmail = contactEmail;
    this.contactPhone = contactPhone;
    this.shippingAddress = shippingAddress;
    this.billingAddress = billingAddress;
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
      String customerType,
      String businessRegistrationNumber,
      String contactName,
      String contactEmail,
      String contactPhone,
      String shippingAddress,
      String billingAddress,
      String notes,
      Long updatedBy) {
    this.name = name;
    this.customerType = customerType;
    this.businessRegistrationNumber = businessRegistrationNumber;
    this.contactName = contactName;
    this.contactEmail = contactEmail;
    this.contactPhone = contactPhone;
    this.shippingAddress = shippingAddress;
    this.billingAddress = billingAddress;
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
