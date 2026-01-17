package me.daejeong.andromeda.api.mock.user;

import java.util.List;
import me.daejeong.andromeda.common.dto.user.PermissionInfo;
import me.daejeong.andromeda.common.service.user.PermissionService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Mock 권한 서비스 */
@Service
@Profile("mock")
public class MockPermissionService implements PermissionService {

  @Override
  public List<PermissionInfo> getPermissions(ServiceContext context) {
    return List.of(
        PermissionInfo.builder()
            .code("USER_READ")
            .name("사용자 조회")
            .description("사용자 목록 및 상세 정보 조회")
            .category("USER")
            .build(),
        PermissionInfo.builder()
            .code("USER_WRITE")
            .name("사용자 관리")
            .description("사용자 생성, 수정, 삭제")
            .category("USER")
            .build(),
        PermissionInfo.builder()
            .code("PRODUCT_READ")
            .name("상품 조회")
            .description("상품 목록 및 상세 정보 조회")
            .category("PRODUCT")
            .build(),
        PermissionInfo.builder()
            .code("PRODUCT_WRITE")
            .name("상품 관리")
            .description("상품 생성, 수정, 삭제")
            .category("PRODUCT")
            .build(),
        PermissionInfo.builder()
            .code("INVENTORY_READ")
            .name("재고 조회")
            .description("재고 현황 조회")
            .category("INVENTORY")
            .build(),
        PermissionInfo.builder()
            .code("INVENTORY_WRITE")
            .name("재고 관리")
            .description("재고 조정, 이동")
            .category("INVENTORY")
            .build(),
        PermissionInfo.builder()
            .code("PURCHASE_READ")
            .name("구매 조회")
            .description("발주 목록 및 상세 조회")
            .category("PURCHASE")
            .build(),
        PermissionInfo.builder()
            .code("PURCHASE_WRITE")
            .name("구매 관리")
            .description("발주 생성, 승인, 취소")
            .category("PURCHASE")
            .build(),
        PermissionInfo.builder()
            .code("SALES_READ")
            .name("판매 조회")
            .description("주문 목록 및 상세 조회")
            .category("SALES")
            .build(),
        PermissionInfo.builder()
            .code("SALES_WRITE")
            .name("판매 관리")
            .description("주문 확정, 취소")
            .category("SALES")
            .build(),
        PermissionInfo.builder()
            .code("INBOUND_READ")
            .name("입고 조회")
            .description("입고 목록 및 상세 조회")
            .category("INBOUND")
            .build(),
        PermissionInfo.builder()
            .code("INBOUND_WRITE")
            .name("입고 관리")
            .description("입고 검수, 완료 처리")
            .category("INBOUND")
            .build(),
        PermissionInfo.builder()
            .code("OUTBOUND_READ")
            .name("출고 조회")
            .description("출고 목록 및 상세 조회")
            .category("OUTBOUND")
            .build(),
        PermissionInfo.builder()
            .code("OUTBOUND_WRITE")
            .name("출고 관리")
            .description("피킹, 패킹, 출하")
            .category("OUTBOUND")
            .build(),
        PermissionInfo.builder()
            .code("ANALYTICS_READ")
            .name("분석/리포트 조회")
            .description("대시보드, 분석 데이터 조회")
            .category("ANALYTICS")
            .build(),
        PermissionInfo.builder()
            .code("SETTINGS_READ")
            .name("설정 조회")
            .description("시스템 설정 조회")
            .category("SETTINGS")
            .build(),
        PermissionInfo.builder()
            .code("SETTINGS_WRITE")
            .name("설정 관리")
            .description("시스템 설정 변경")
            .category("SETTINGS")
            .build());
  }

  @Override
  public List<PermissionInfo> getPermissionsByDomain(String domain, ServiceContext context) {
    return getPermissions(context).stream()
        .filter(p -> domain.equalsIgnoreCase(p.category()))
        .toList();
  }
}
