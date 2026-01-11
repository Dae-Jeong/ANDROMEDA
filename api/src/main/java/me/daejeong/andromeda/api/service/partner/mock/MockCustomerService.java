package me.daejeong.andromeda.api.service.partner.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.partner.CreateCustomerRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateCustomerRequest;
import me.daejeong.andromeda.api.dto.response.partner.CustomerHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerSalesSummaryResponse;
import me.daejeong.andromeda.api.dto.search.CustomerSearchCriteria;
import me.daejeong.andromeda.api.service.partner.CustomerService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockCustomerService implements CustomerService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, CustomerResponse> customers = new ConcurrentHashMap<>();

  public MockCustomerService() {
    initMockData();
  }

  private void initMockData() {
    customers.put(
        1L,
        CustomerResponse.builder()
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
        CustomerResponse.builder()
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
        CustomerResponse.builder()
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
  public List<CustomerResponse> getCustomers(
      CustomerSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(customers.values());
  }

  @Override
  public CustomerResponse getCustomer(Long id, RequestContext context) {
    return customers.get(id);
  }

  @Override
  public CustomerResponse createCustomer(CreateCustomerRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    CustomerResponse customer =
        CustomerResponse.builder()
            .id(id)
            .code(request.code())
            .name(request.name())
            .customerType(request.customerType())
            .businessRegistrationNumber(request.businessRegistrationNumber())
            .contactName(request.contactName())
            .contactEmail(request.contactEmail())
            .contactPhone(request.contactPhone())
            .shippingAddress(request.shippingAddress())
            .billingAddress(request.billingAddress())
            .notes(request.notes())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    customers.put(id, customer);
    return customer;
  }

  @Override
  public CustomerResponse updateCustomer(
      Long id, UpdateCustomerRequest request, RequestContext context) {
    CustomerResponse existing = customers.get(id);
    if (existing == null) return null;

    CustomerResponse updated =
        CustomerResponse.builder()
            .id(id)
            .code(existing.code())
            .name(request.name() != null ? request.name() : existing.name())
            .customerType(
                request.customerType() != null ? request.customerType() : existing.customerType())
            .businessRegistrationNumber(
                request.businessRegistrationNumber() != null
                    ? request.businessRegistrationNumber()
                    : existing.businessRegistrationNumber())
            .contactName(
                request.contactName() != null ? request.contactName() : existing.contactName())
            .contactEmail(
                request.contactEmail() != null ? request.contactEmail() : existing.contactEmail())
            .contactPhone(
                request.contactPhone() != null ? request.contactPhone() : existing.contactPhone())
            .shippingAddress(
                request.shippingAddress() != null
                    ? request.shippingAddress()
                    : existing.shippingAddress())
            .billingAddress(
                request.billingAddress() != null
                    ? request.billingAddress()
                    : existing.billingAddress())
            .notes(request.notes() != null ? request.notes() : existing.notes())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    customers.put(id, updated);
    return updated;
  }

  @Override
  public void deleteCustomer(Long id, RequestContext context) {
    customers.remove(id);
  }

  @Override
  public List<CustomerHistoryResponse> getCustomerHistory(
      Long id, CursorPageRequest page, RequestContext context) {
    CustomerResponse customer = customers.get(id);
    if (customer == null) return List.of();

    return List.of(
        CustomerHistoryResponse.builder()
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
  public CustomerSalesSummaryResponse getSalesSummary(Long id, RequestContext context) {
    CustomerResponse customer = customers.get(id);
    if (customer == null) return null;

    return CustomerSalesSummaryResponse.builder()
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
                CustomerSalesSummaryResponse.TopPurchasedProduct.builder()
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .orderCount(10L)
                    .purchasedQuantity(BigDecimal.valueOf(20))
                    .revenue(BigDecimal.valueOf(30000000))
                    .revenueRatio(BigDecimal.valueOf(60.0))
                    .build(),
                CustomerSalesSummaryResponse.TopPurchasedProduct.builder()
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
