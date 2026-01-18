package me.daejeong.andromeda.common.service.partner.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.partner.CreateCustomerCommand;
import me.daejeong.andromeda.common.dto.partner.CustomerHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSalesSummaryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateCustomerCommand;
import me.daejeong.andromeda.common.repository.partner.CustomerRepository;
import me.daejeong.andromeda.common.service.partner.CustomerService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 고객 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

  private final CustomerRepository customerRepository;

  @Override
  public List<CustomerInfo> getCustomers(CustomerSearchCondition condition, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public CustomerInfo getCustomer(Long id) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public CustomerInfo createCustomer(CreateCustomerCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public CustomerInfo updateCustomer(
      Long id, UpdateCustomerCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteCustomer(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<CustomerHistoryInfo> getCustomerHistory(Long id, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public CustomerSalesSummaryInfo getSalesSummary(Long id) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
