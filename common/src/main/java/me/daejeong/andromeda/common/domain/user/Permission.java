package me.daejeong.andromeda.common.domain.user;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 권한 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Permission {

  /** 권한 코드 (PK) */
  @Id
  @Column(length = 100)
  private String code;

  /** 권한 이름 */
  @Column(nullable = false)
  private String name;

  /** 권한 설명 */
  private String description;

  /** 권한 카테고리 (예: USER, PRODUCT, INVENTORY) */
  @Column(nullable = false)
  private String category;

  public Permission(String code, String name, String description, String category) {
    this.code = code;
    this.name = name;
    this.description = description;
    this.category = category;
  }
}
