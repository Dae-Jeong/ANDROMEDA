package me.daejeong.andromeda.api.mock.partner;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.partner.CreateCustomerCommand;
import me.daejeong.andromeda.common.dto.partner.CustomerHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSalesSummaryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateCustomerCommand;
import me.daejeong.andromeda.common.service.partner.CustomerService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockCustomerService implements CustomerService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, CustomerInfo> customers = new ConcurrentHashMap<>();

  public MockCustomerService() {
    initMockData();
  }

  private void initMockData() {
    customers.put(
        1L,
        CustomerInfo.builder()
            .id(1L)
            .code("CUS001")
            .name("고객A")
            .customerType("CORPORATE")
            .businessRegistrationNumber("111-22-33333")
            .contactName("김고객")
            .contactEmail("customerA@example.com")
            .contactPhone("010-1111-2222")
            .shippingAddress("서울시 송파구")
            .billingAddress("서울시 송파구")
            .notes("VIP 고객")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(200))
            .createdBy(1L)
            .build());

    customers.put(
        2L,
        CustomerInfo.builder()
            .id(2L)
            .code("CUS002")
            .name("고객B")
            .customerType("CORPORATE")
            .businessRegistrationNumber("222-33-44444")
            .contactName("이고객")
            .contactEmail("customerB@example.com")
            .contactPhone("010-2222-3333")
            .shippingAddress("부산시 해운대구")
            .billingAddress("부산시 해운대구")
            .notes("일반 고객")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(150))
            .createdBy(1L)
            .build());

    customers.put(
        3L,
        CustomerInfo.builder()
            .id(3L)
            .code("CUS003")
            .name("고객C")
            .customerType("INDIVIDUAL")
            .businessRegistrationNumber(null)
            .contactName("박고객")
            .contactEmail("customerC@example.com")
            .contactPhone("010-3333-4444")
            .shippingAddress("대구시 중구")
            .billingAddress("대구시 중구")
            .notes("개인 고객")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<CustomerInfo> getCustomers(CustomerSearchCondition condition, PageRequest page) {
    return new ArrayList<>(customers.values());
  }

  @Override
  public CustomerInfo getCustomer(Long id) {
    return customers.get(id);
  }

  @Override
  public CustomerInfo createCustomer(CreateCustomerCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    CustomerInfo customer =
        CustomerInfo.builder()
            .id(id)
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
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    customers.put(id, customer);
    return customer;
  }

  @Override
  public CustomerInfo updateCustomer(
      Long id, UpdateCustomerCommand command, ServiceContext context) {
    CustomerInfo existing = customers.get(id);
    if (existing == null) return null;

    CustomerInfo updated =
        CustomerInfo.builder()
            .id(id)
            .code(existing.code())
            .name(command.name() != null ? command.name() : existing.name())
            .customerType(
                command.customerType() != null ? command.customerType() : existing.customerType())
            .businessRegistrationNumber(
                command.businessRegistrationNumber() != null
                    ? command.businessRegistrationNumber()
                    : existing.businessRegistrationNumber())
            .contactName(
                command.contactName() != null ? command.contactName() : existing.contactName())
            .contactEmail(
                command.contactEmail() != null ? command.contactEmail() : existing.contactEmail())
            .contactPhone(
                command.contactPhone() != null ? command.contactPhone() : existing.contactPhone())
            .shippingAddress(
                command.shippingAddress() != null
                    ? command.shippingAddress()
                    : existing.shippingAddress())
            .billingAddress(
                command.billingAddress() != null
                    ? command.billingAddress()
                    : existing.billingAddress())
            .notes(command.notes() != null ? command.notes() : existing.notes())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    customers.put(id, updated);
    return updated;
  }

  @Override
  public void deleteCustomer(Long id, ServiceContext context) {
    customers.remove(id);
  }

  @Override
  public List<CustomerHistoryInfo> getCustomerHistory(Long id, PageRequest page) {
    CustomerInfo customer = customers.get(id);
    if (customer == null) return List.of();

    return List.of(
        CustomerHistoryInfo.builder()
            .id(1L)
            .customerId(id)
            .customerCode(customer.code())
            .customerName(customer.name())
            .customerType(customer.customerType())
            .businessRegistrationNumber(customer.businessRegistrationNumber())
            .contactName(customer.contactName())
            .contactEmail(customer.contactEmail())
            .contactPhone(customer.contactPhone())
            .shippingAddress(customer.shippingAddress())
            .billingAddress(customer.billingAddress())
            .notes(customer.notes())
            .validFrom(customer.createdAt())
            .validTo(null)
            .changeReason("최초 등록")
            .changedBy(customer.createdBy())
            .changedByName("admin")
            .build());
  }

  @Override
  public CustomerSalesSummaryInfo getSalesSummary(Long id) {
    CustomerInfo customer = customers.get(id);
    if (customer == null) return null;

    return CustomerSalesSummaryInfo.builder()
        .customerId(id)
        .customerCode(customer.code())
        .customerName(customer.name())
        .totalOrderCount(25L)
        .totalRevenue(BigDecimal.valueOf(50000000))
        .averageOrderAmount(BigDecimal.valueOf(2000000))
        .firstOrderDate(LocalDate.now().minusMonths(6))
        .lastOrderDate(LocalDate.now().minusDays(7))
        .periodStartDate(LocalDate.now().minusMonths(1))
        .periodEndDate(LocalDate.now())
        .periodOrderCount(5L)
        .periodRevenue(BigDecimal.valueOf(10000000))
        .growthRate(BigDecimal.valueOf(15.5))
        .topProducts(
            List.of(
                CustomerSalesSummaryInfo.TopPurchasedProduct.builder()
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .orderCount(10L)
                    .purchasedQuantity(BigDecimal.valueOf(20))
                    .revenue(BigDecimal.valueOf(30000000))
                    .revenueRatio(BigDecimal.valueOf(60.0))
                    .build(),
                CustomerSalesSummaryInfo.TopPurchasedProduct.builder()
                    .productId(2L)
                    .productCode("PRD002")
                    .productName("마우스 B")
                    .orderCount(15L)
                    .purchasedQuantity(BigDecimal.valueOf(50))
                    .revenue(BigDecimal.valueOf(1750000))
                    .revenueRatio(BigDecimal.valueOf(3.5))
                    .build()))
        .build();
  }
}
