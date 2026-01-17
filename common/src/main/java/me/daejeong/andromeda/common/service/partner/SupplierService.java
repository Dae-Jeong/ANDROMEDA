package me.daejeong.andromeda.common.service.partner;

import java.util.List;
import me.daejeong.andromeda.common.dto.partner.AddSupplierProductCommand;
import me.daejeong.andromeda.common.dto.partner.CreateSupplierCommand;
import me.daejeong.andromeda.common.dto.partner.SupplierHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierProductInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateSupplierCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 공급사 서비스 */
public interface SupplierService {

  /** 공급사 목록 조회 */
  List<SupplierInfo> getSuppliers(SupplierSearchCondition condition, PageRequest page);

  /** 공급사 상세 조회 */
  SupplierInfo getSupplier(Long id);

  /** 공급사 생성 */
  SupplierInfo createSupplier(CreateSupplierCommand command, ServiceContext context);

  /** 공급사 수정 */
  SupplierInfo updateSupplier(Long id, UpdateSupplierCommand command, ServiceContext context);

  /** 공급사 삭제 */
  void deleteSupplier(Long id, ServiceContext context);

  /** 공급사 변경 이력 조회 */
  List<SupplierHistoryInfo> getSupplierHistory(Long id, PageRequest page);

  /** 공급사별 공급 제품 조회 */
  List<SupplierProductInfo> getSupplierProducts(Long id, PageRequest page);

  /** 공급 제품 매핑 */
  SupplierProductInfo addSupplierProduct(
      Long id, AddSupplierProductCommand command, ServiceContext context);

  /** 공급 제품 매핑 해제 */
  void removeSupplierProduct(Long id, Long productId, ServiceContext context);
}
