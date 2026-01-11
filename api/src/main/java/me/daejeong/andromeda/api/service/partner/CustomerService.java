package me.daejeong.andromeda.api.service.partner;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.partner.CreateCustomerRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateCustomerRequest;
import me.daejeong.andromeda.api.dto.response.partner.CustomerHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerSalesSummaryResponse;
import me.daejeong.andromeda.api.dto.search.CustomerSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 고객 서비스 */
public interface CustomerService {

  /** 고객 목록 조회 */
  List<CustomerResponse> getCustomers(
      CustomerSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 고객 상세 조회 */
  CustomerResponse getCustomer(Long id, RequestContext context);

  /** 고객 생성 */
  CustomerResponse createCustomer(CreateCustomerRequest request, RequestContext context);

  /** 고객 수정 */
  CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request, RequestContext context);

  /** 고객 삭제 */
  void deleteCustomer(Long id, RequestContext context);

  /** 고객 변경 이력 조회 */
  List<CustomerHistoryResponse> getCustomerHistory(
      Long id, CursorPageRequest page, RequestContext context);

  /** 고객 매출 요약 조회 */
  CustomerSalesSummaryResponse getSalesSummary(Long id, RequestContext context);
}
