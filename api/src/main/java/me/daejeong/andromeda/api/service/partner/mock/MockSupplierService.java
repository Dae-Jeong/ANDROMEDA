package me.daejeong.andromeda.api.service.partner.mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.partner.AddSupplierProductRequest;
import me.daejeong.andromeda.api.dto.request.partner.CreateSupplierRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateSupplierRequest;
import me.daejeong.andromeda.api.dto.response.partner.SupplierHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierProductResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierResponse;
import me.daejeong.andromeda.api.dto.search.SupplierSearchCriteria;
import me.daejeong.andromeda.api.service.partner.SupplierService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockSupplierService implements SupplierService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, SupplierResponse> suppliers = new ConcurrentHashMap<>();

  public MockSupplierService() {
    initMockData();
  }

  private void initMockData() {
    suppliers.put(
        1L,
        SupplierResponse.builder()
            .id(1L)
            .code("SUP001")
            .name("삼성전자")
            .businessRegistrationNumber("123-45-67890")
            .contactName("김삼성")
            .contactEmail("samsung@example.com")
            .contactPhone("02-1234-5678")
            .address("서울시 강남구")
            .notes("주요 전자제품 공급사")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());

    suppliers.put(
        2L,
        SupplierResponse.builder()
            .id(2L)
            .code("SUP002")
            .name("LG전자")
            .businessRegistrationNumber("234-56-78901")
            .contactName("이엘지")
            .contactEmail("lg@example.com")
            .contactPhone("02-2345-6789")
            .address("서울시 서초구")
            .notes("가전 제품 공급사")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(90))
            .createdBy(1L)
            .build());

    suppliers.put(
        3L,
        SupplierResponse.builder()
            .id(3L)
            .code("SUP003")
            .name("현대물류")
            .businessRegistrationNumber("345-67-89012")
            .contactName("박현대")
            .contactEmail("hyundai@example.com")
            .contactPhone("02-3456-7890")
            .address("경기도 성남시")
            .notes("물류 용품 공급사")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(80))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<SupplierResponse> getSuppliers(
      SupplierSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(suppliers.values());
  }

  @Override
  public SupplierResponse getSupplier(Long id, RequestContext context) {
    return suppliers.get(id);
  }

  @Override
  public SupplierResponse createSupplier(CreateSupplierRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    SupplierResponse supplier =
        SupplierResponse.builder()
            .id(id)
            .code(request.code())
            .name(request.name())
            .businessRegistrationNumber(request.businessRegistrationNumber())
            .contactName(request.contactName())
            .contactEmail(request.contactEmail())
            .contactPhone(request.contactPhone())
            .address(request.address())
            .notes(request.notes())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    suppliers.put(id, supplier);
    return supplier;
  }

  @Override
  public SupplierResponse updateSupplier(
      Long id, UpdateSupplierRequest request, RequestContext context) {
    SupplierResponse existing = suppliers.get(id);
    if (existing == null) return null;

    SupplierResponse updated =
        SupplierResponse.builder()
            .id(id)
            .code(existing.code())
            .name(request.name() != null ? request.name() : existing.name())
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
            .address(request.address() != null ? request.address() : existing.address())
            .notes(request.notes() != null ? request.notes() : existing.notes())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    suppliers.put(id, updated);
    return updated;
  }

  @Override
  public void deleteSupplier(Long id, RequestContext context) {
    suppliers.remove(id);
  }

  @Override
  public List<SupplierHistoryResponse> getSupplierHistory(
      Long id, CursorPageRequest page, RequestContext context) {
    SupplierResponse supplier = suppliers.get(id);
    if (supplier == null) return List.of();

    return List.of(
        SupplierHistoryResponse.builder()
            .id(1L)
            .supplierId(id)
            .supplierCode(supplier.code())
            .supplierName(supplier.name())
            .businessRegistrationNumber(supplier.businessRegistrationNumber())
            .contactName(supplier.contactName())
            .contactEmail(supplier.contactEmail())
            .contactPhone(supplier.contactPhone())
            .address(supplier.address())
            .notes(supplier.notes())
            .validFrom(supplier.createdAt())
            .validTo(null)
            .changeReason("최초 등록")
            .changedBy(supplier.createdBy())
            .changedByName("admin")
            .build());
  }

  @Override
  public List<SupplierProductResponse> getSupplierProducts(
      Long id, CursorPageRequest page, RequestContext context) {
    return List.of(
        SupplierProductResponse.builder()
            .id(1L)
            .supplierId(id)
            .productId(1L)
            .productCode("PRD001")
            .productName("노트북 A")
            .categoryName("전자제품")
            .baseUnitCode("EA")
            .supplierProductCode("SP-NB-001")
            .unitPrice(BigDecimal.valueOf(1000000))
            .supplyUnit("EA")
            .minimumOrderQuantity(BigDecimal.ONE)
            .leadTimeDays(5)
            .active(true)
            .notes("주력 상품")
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build(),
        SupplierProductResponse.builder()
            .id(2L)
            .supplierId(id)
            .productId(2L)
            .productCode("PRD002")
            .productName("마우스 B")
            .categoryName("전자제품")
            .baseUnitCode("EA")
            .supplierProductCode("SP-MS-002")
            .unitPrice(BigDecimal.valueOf(35000))
            .supplyUnit("EA")
            .minimumOrderQuantity(BigDecimal.TEN)
            .leadTimeDays(3)
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(25))
            .createdBy(1L)
            .build());
  }

  @Override
  public SupplierProductResponse addSupplierProduct(
      Long id, AddSupplierProductRequest request, RequestContext context) {
    return SupplierProductResponse.builder()
        .id(idGenerator.incrementAndGet())
        .supplierId(id)
        .productId(request.productId())
        .productCode("PRD" + request.productId())
        .productName("상품")
        .categoryName("기타")
        .baseUnitCode("EA")
        .supplierProductCode("SP-" + request.productId())
        .unitPrice(BigDecimal.ZERO)
        .supplyUnit("EA")
        .minimumOrderQuantity(BigDecimal.ONE)
        .leadTimeDays(7)
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(context.userId())
        .build();
  }

  @Override
  public void removeSupplierProduct(Long id, Long productId, RequestContext context) {
    // Mock: 제거 성공
  }
}
