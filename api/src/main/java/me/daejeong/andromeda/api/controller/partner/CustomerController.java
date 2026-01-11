package me.daejeong.andromeda.api.controller.partner;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.partner.CreateCustomerRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateCustomerRequest;
import me.daejeong.andromeda.api.dto.response.partner.CustomerHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerSalesSummaryResponse;
import me.daejeong.andromeda.api.dto.search.CustomerSearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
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

  // private final CustomerService customerService;

  /** 고객 목록 조회 */
  @GetMapping
  public ApiResponse<List<CustomerResponse>> getCustomers(
      @ModelAttribute CustomerSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("CustomerService 구현 필요");
  }

  /** 고객 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<CustomerResponse> getCustomer(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("CustomerService 구현 필요");
  }

  /** 고객 생성 */
  @PostMapping
  public ApiResponse<CustomerResponse> createCustomer(
      @RequestBody @Valid CreateCustomerRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("CustomerService 구현 필요");
  }

  /** 고객 수정 (부분 수정, history 생성) */
  @PatchMapping("/{id}")
  public ApiResponse<CustomerResponse> updateCustomer(
      @PathVariable Long id,
      @RequestBody @Valid UpdateCustomerRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("CustomerService 구현 필요");
  }

  /** 고객 삭제 (soft delete) */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteCustomer(@PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("CustomerService 구현 필요");
  }

  /** 고객 변경 이력 조회 */
  @GetMapping("/{id}/history")
  public ApiResponse<List<CustomerHistoryResponse>> getCustomerHistory(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("CustomerService 구현 필요");
  }

  /** 고객별 판매 요약 */
  @GetMapping("/{id}/sales-summary")
  public ApiResponse<CustomerSalesSummaryResponse> getSalesSummary(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("CustomerService 구현 필요");
  }
}
