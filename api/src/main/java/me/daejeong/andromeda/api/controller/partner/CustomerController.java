package me.daejeong.andromeda.api.controller.partner;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.partner.CustomerDocs;
import me.daejeong.andromeda.api.dto.request.partner.CreateCustomerRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateCustomerRequest;
import me.daejeong.andromeda.api.dto.response.partner.CustomerHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerSalesSummaryResponse;
import me.daejeong.andromeda.api.dto.search.CustomerSearchCriteria;
import me.daejeong.andromeda.api.mapper.partner.PartnerMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.partner.CustomerService;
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
 * 고객 관리 API
 *
 * <p>고객 CRUD, 변경 이력, 매출 요약 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

  private final CustomerService customerService;
  private final PartnerMapper partnerMapper;

  /** 고객 목록 조회 */
  @ApiDocs(CustomerDocs.GetCustomers.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<CustomerResponse>>> getCustomers(
      @ModelAttribute CustomerSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = partnerMapper.toCondition(criteria);
    var pageRequest = partnerMapper.toPageRequest(page);
    var result = customerService.getCustomers(condition, pageRequest);
    return ApiResponse.ok(partnerMapper.toCustomerResponseList(result));
  }

  /** 고객 상세 조회 */
  @ApiDocs(CustomerDocs.GetCustomer.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<CustomerResponse>> getCustomer(
      @PathVariable Long id, @Context RequestContext context) {
    var result = customerService.getCustomer(id);
    return ApiResponse.ok(partnerMapper.toResponse(result));
  }

  /** 고객 생성 */
  @ApiDocs(CustomerDocs.CreateCustomer.class)
  @PostMapping
  public ResponseEntity<ApiBody<CustomerResponse>> createCustomer(
      @RequestBody @Valid CreateCustomerRequest request, @Context RequestContext context) {
    var command = partnerMapper.toCommand(request);
    var serviceContext = partnerMapper.toServiceContext(context);
    var result = customerService.createCustomer(command, serviceContext);
    return ApiResponse.created(partnerMapper.toResponse(result));
  }

  /** 고객 수정 (부분 수정, history 생성) */
  @ApiDocs(CustomerDocs.UpdateCustomer.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<CustomerResponse>> updateCustomer(
      @PathVariable Long id,
      @RequestBody @Valid UpdateCustomerRequest request,
      @Context RequestContext context) {
    var command = partnerMapper.toCommand(request);
    var serviceContext = partnerMapper.toServiceContext(context);
    var result = customerService.updateCustomer(id, command, serviceContext);
    return ApiResponse.ok(partnerMapper.toResponse(result));
  }

  /** 고객 삭제 (soft delete) */
  @ApiDocs(CustomerDocs.DeleteCustomer.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCustomer(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = partnerMapper.toServiceContext(context);
    customerService.deleteCustomer(id, serviceContext);
    return ApiResponse.noContent();
  }

  /** 고객 변경 이력 조회 */
  @ApiDocs(CustomerDocs.GetCustomerHistory.class)
  @GetMapping("/{id}/history")
  public ResponseEntity<ApiBody<List<CustomerHistoryResponse>>> getCustomerHistory(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = partnerMapper.toPageRequest(page);
    var result = customerService.getCustomerHistory(id, pageRequest);
    return ApiResponse.ok(partnerMapper.toCustomerHistoryResponseList(result));
  }

  /** 고객별 판매 요약 */
  @ApiDocs(CustomerDocs.GetSalesSummary.class)
  @GetMapping("/{id}/sales-summary")
  public ResponseEntity<ApiBody<CustomerSalesSummaryResponse>> getSalesSummary(
      @PathVariable Long id, @Context RequestContext context) {
    var result = customerService.getSalesSummary(id);
    return ApiResponse.ok(partnerMapper.toResponse(result));
  }
}
