package me.daejeong.andromeda.common.service.partner;

import java.util.List;
import me.daejeong.andromeda.common.dto.partner.CreateCustomerCommand;
import me.daejeong.andromeda.common.dto.partner.CustomerHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSalesSummaryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateCustomerCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 고객 서비스 */
public interface CustomerService {

  /** 고객 목록 조회 */
  List<CustomerInfo> getCustomers(CustomerSearchCondition condition, PageRequest page);

  /** 고객 상세 조회 */
  CustomerInfo getCustomer(Long id);

  /** 고객 생성 */
  CustomerInfo createCustomer(CreateCustomerCommand command, ServiceContext context);

  /** 고객 수정 */
  CustomerInfo updateCustomer(Long id, UpdateCustomerCommand command, ServiceContext context);

  /** 고객 삭제 */
  void deleteCustomer(Long id, ServiceContext context);

  /** 고객 변경 이력 조회 */
  List<CustomerHistoryInfo> getCustomerHistory(Long id, PageRequest page);

  /** 고객 매출 요약 조회 */
  CustomerSalesSummaryInfo getSalesSummary(Long id);
}
