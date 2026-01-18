package me.daejeong.andromeda.common.service.partner.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.dto.partner.CreateCustomerCommand;
import me.daejeong.andromeda.common.dto.partner.CustomerHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSalesSummaryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateCustomerCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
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
    var customer =
        customerRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_001));

    return toInfo(customer);
  }

  @Override
  @Transactional
  public CustomerInfo createCustomer(CreateCustomerCommand command, ServiceContext context) {
    // 코드 중복 검증
    if (customerRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.PARTNER_002);
    }

    var customer =
        Customer.builder()
            .code(command.code())
            .name(command.name())
            .customerType(command.customerType())
            .businessRegistrationNumber(command.businessRegistrationNumber())
            .contactName(command.contactName())
            .contactEmail(command.contactEmail())
            .contactPhone(command.contactPhone())
            .shippingAddress(command.shippingAddress())
            .billingAddress(command.billingAddress())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = customerRepository.save(customer);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public CustomerInfo updateCustomer(
      Long id, UpdateCustomerCommand command, ServiceContext context) {
    var customer =
        customerRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_001));

    customer.update(
        command.name(),
        command.customerType(),
        command.businessRegistrationNumber(),
        command.contactName(),
        command.contactEmail(),
        command.contactPhone(),
        command.shippingAddress(),
        command.billingAddress(),
        command.notes(),
        context.userId());

    return toInfo(customer);
  }

  @Override
  @Transactional
  public void deleteCustomer(Long id, ServiceContext context) {
    var customer =
        customerRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_001));

    customer.deactivate(context.userId());
  }

  @Override
  public List<CustomerHistoryInfo> getCustomerHistory(Long id, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public CustomerSalesSummaryInfo getSalesSummary(Long id) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  private CustomerInfo toInfo(Customer customer) {
    return CustomerInfo.builder()
        .id(customer.getId())
        .code(customer.getCode())
        .name(customer.getName())
        .customerType(customer.getCustomerType())
        .businessRegistrationNumber(customer.getBusinessRegistrationNumber())
        .contactName(customer.getContactName())
        .contactEmail(customer.getContactEmail())
        .contactPhone(customer.getContactPhone())
        .shippingAddress(customer.getShippingAddress())
        .billingAddress(customer.getBillingAddress())
        .notes(customer.getNotes())
        .active(customer.getActive())
        .createdAt(customer.getCreatedAt())
        .createdBy(customer.getCreatedBy())
        .updatedAt(customer.getUpdatedAt())
        .updatedBy(customer.getUpdatedBy())
        .build();
  }
}
