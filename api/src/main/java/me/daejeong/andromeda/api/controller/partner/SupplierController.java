package me.daejeong.andromeda.api.controller.partner;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.partner.SupplierDocs;
import me.daejeong.andromeda.api.dto.request.partner.AddSupplierProductRequest;
import me.daejeong.andromeda.api.dto.request.partner.CreateSupplierRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateSupplierRequest;
import me.daejeong.andromeda.api.dto.response.partner.SupplierHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierProductResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierResponse;
import me.daejeong.andromeda.api.dto.search.SupplierSearchCriteria;
import me.daejeong.andromeda.api.mapper.partner.PartnerMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.partner.SupplierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 공급사 관리 API
 *
 * <p>공급사 CRUD, 변경 이력, 공급 제품 관리 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
public class SupplierController {

  private final SupplierService supplierService;
  private final PartnerMapper partnerMapper;

  /** 공급사 목록 조회 */
  @ApiDocs(SupplierDocs.GetSuppliers.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<SupplierResponse>>> getSuppliers(
      @ModelAttribute SupplierSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = partnerMapper.toCondition(criteria);
    var pageRequest = partnerMapper.toPageRequest(page);
    var result = supplierService.getSuppliers(condition, pageRequest);
    return ApiResponse.ok(partnerMapper.toSupplierResponseList(result));
  }

  /** 공급사 상세 조회 */
  @ApiDocs(SupplierDocs.GetSupplier.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<SupplierResponse>> getSupplier(
      @PathVariable Long id, @Context RequestContext context) {
    var result = supplierService.getSupplier(id);
    return ApiResponse.ok(partnerMapper.toResponse(result));
  }

  /** 공급사 생성 */
  @ApiDocs(SupplierDocs.CreateSupplier.class)
  @PostMapping
  public ResponseEntity<ApiBody<SupplierResponse>> createSupplier(
      @RequestBody @Valid CreateSupplierRequest request, @Context RequestContext context) {
    var command = partnerMapper.toCommand(request);
    var serviceContext = partnerMapper.toServiceContext(context);
    var result = supplierService.createSupplier(command, serviceContext);
    return ApiResponse.created(partnerMapper.toResponse(result));
  }

  /** 공급사 수정 (부분 수정, history 생성) */
  @ApiDocs(SupplierDocs.UpdateSupplier.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<SupplierResponse>> updateSupplier(
      @PathVariable Long id,
      @RequestBody @Valid UpdateSupplierRequest request,
      @Context RequestContext context) {
    var command = partnerMapper.toCommand(request);
    var serviceContext = partnerMapper.toServiceContext(context);
    var result = supplierService.updateSupplier(id, command, serviceContext);
    return ApiResponse.ok(partnerMapper.toResponse(result));
  }

  /** 공급사 삭제 (soft delete) */
  @ApiDocs(SupplierDocs.DeleteSupplier.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteSupplier(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = partnerMapper.toServiceContext(context);
    supplierService.deleteSupplier(id, serviceContext);
    return ApiResponse.noContent();
  }

  /** 공급사 변경 이력 조회 */
  @ApiDocs(SupplierDocs.GetSupplierHistory.class)
  @GetMapping("/{id}/history")
  public ResponseEntity<ApiBody<List<SupplierHistoryResponse>>> getSupplierHistory(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = partnerMapper.toPageRequest(page);
    var result = supplierService.getSupplierHistory(id, pageRequest);
    return ApiResponse.ok(partnerMapper.toSupplierHistoryResponseList(result));
  }

  /** 공급사별 공급 제품 목록 */
  @ApiDocs(SupplierDocs.GetSupplierProducts.class)
  @GetMapping("/{id}/products")
  public ResponseEntity<ApiBody<List<SupplierProductResponse>>> getSupplierProducts(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = partnerMapper.toPageRequest(page);
    var result = supplierService.getSupplierProducts(id, pageRequest);
    return ApiResponse.ok(partnerMapper.toSupplierProductResponseList(result));
  }

  /** 공급 제품 매핑 */
  @ApiDocs(SupplierDocs.AddSupplierProduct.class)
  @PostMapping("/{id}/products")
  public ResponseEntity<ApiBody<SupplierProductResponse>> addSupplierProduct(
      @PathVariable Long id,
      @RequestBody @Valid AddSupplierProductRequest request,
      @Context RequestContext context) {
    var command = partnerMapper.toCommand(request);
    var serviceContext = partnerMapper.toServiceContext(context);
    var result = supplierService.addSupplierProduct(id, command, serviceContext);
    return ApiResponse.created(partnerMapper.toResponse(result));
  }

  /** 공급 제품 매핑 해제 */
  @ApiDocs(SupplierDocs.RemoveSupplierProduct.class)
  @DeleteMapping("/{id}/products/{productId}")
  public ResponseEntity<Void> removeSupplierProduct(
      @PathVariable Long id, @PathVariable Long productId, @Context RequestContext context) {
    var serviceContext = partnerMapper.toServiceContext(context);
    supplierService.removeSupplierProduct(id, productId, serviceContext);
    return ApiResponse.noContent();
  }
}
