package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.user.Permission;

/** 권한 테스트 픽스처 */
public class PermissionFixture {

  // ========== Entity ==========

  /** 기본 권한 엔티티 생성 */
  public static Permission permission() {
    return new Permission("USER_READ", "사용자 조회", "사용자 정보를 조회할 수 있는 권한", "USER");
  }

  /** 커스텀 권한 생성 */
  public static Permission permission(String code, String name, String category) {
    return new Permission(code, name, name + " 권한입니다", category);
  }

  /** 사용자 생성 권한 */
  public static Permission userCreatePermission() {
    return new Permission("USER_CREATE", "사용자 생성", "사용자를 생성할 수 있는 권한", "USER");
  }

  /** 사용자 수정 권한 */
  public static Permission userUpdatePermission() {
    return new Permission("USER_UPDATE", "사용자 수정", "사용자 정보를 수정할 수 있는 권한", "USER");
  }

  /** 사용자 삭제 권한 */
  public static Permission userDeletePermission() {
    return new Permission("USER_DELETE", "사용자 삭제", "사용자를 삭제할 수 있는 권한", "USER");
  }

  /** 제품 조회 권한 */
  public static Permission productReadPermission() {
    return new Permission("PRODUCT_READ", "제품 조회", "제품 정보를 조회할 수 있는 권한", "PRODUCT");
  }

  /** 제품 생성 권한 */
  public static Permission productCreatePermission() {
    return new Permission("PRODUCT_CREATE", "제품 생성", "제품을 생성할 수 있는 권한", "PRODUCT");
  }

  /** 재고 조회 권한 */
  public static Permission inventoryReadPermission() {
    return new Permission("INVENTORY_READ", "재고 조회", "재고 정보를 조회할 수 있는 권한", "INVENTORY");
  }
}
