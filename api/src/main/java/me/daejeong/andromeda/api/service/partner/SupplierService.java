package me.daejeong.andromeda.api.service.partner;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.partner.AddSupplierProductRequest;
import me.daejeong.andromeda.api.dto.request.partner.CreateSupplierRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateSupplierRequest;
import me.daejeong.andromeda.api.dto.response.partner.SupplierHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierProductResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierResponse;
import me.daejeong.andromeda.api.dto.search.SupplierSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 공급사 서비스 */
public interface SupplierService {

  /** 공급사 목록 조회 */
  List<SupplierResponse> getSuppliers(
      SupplierSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 공급사 상세 조회 */
  SupplierResponse getSupplier(Long id, RequestContext context);

  /** 공급사 생성 */
  SupplierResponse createSupplier(CreateSupplierRequest request, RequestContext context);

  /** 공급사 수정 */
  SupplierResponse updateSupplier(Long id, UpdateSupplierRequest request, RequestContext context);

  /** 공급사 삭제 */
  void deleteSupplier(Long id, RequestContext context);

  /** 공급사 변경 이력 조회 */
  List<SupplierHistoryResponse> getSupplierHistory(
      Long id, CursorPageRequest page, RequestContext context);

  /** 공급사별 공급 제품 조회 */
  List<SupplierProductResponse> getSupplierProducts(
      Long id, CursorPageRequest page, RequestContext context);

  /** 공급 제품 매핑 */
  SupplierProductResponse addSupplierProduct(
      Long id, AddSupplierProductRequest request, RequestContext context);

  /** 공급 제품 매핑 해제 */
  void removeSupplierProduct(Long id, Long productId, RequestContext context);
}
