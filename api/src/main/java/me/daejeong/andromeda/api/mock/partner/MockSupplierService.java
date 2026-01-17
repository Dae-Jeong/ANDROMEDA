package me.daejeong.andromeda.api.mock.partner;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.partner.AddSupplierProductCommand;
import me.daejeong.andromeda.common.dto.partner.CreateSupplierCommand;
import me.daejeong.andromeda.common.dto.partner.SupplierHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierProductInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateSupplierCommand;
import me.daejeong.andromeda.common.service.partner.SupplierService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockSupplierService implements SupplierService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, SupplierInfo> suppliers = new ConcurrentHashMap<>();

  public MockSupplierService() {
    initMockData();
  }

  private void initMockData() {
    suppliers.put(
        1L,
        SupplierInfo.builder()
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
        SupplierInfo.builder()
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
        SupplierInfo.builder()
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
  public List<SupplierInfo> getSuppliers(SupplierSearchCondition condition, PageRequest page) {
    return new ArrayList<>(suppliers.values());
  }

  @Override
  public SupplierInfo getSupplier(Long id) {
    return suppliers.get(id);
  }

  @Override
  public SupplierInfo createSupplier(CreateSupplierCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    SupplierInfo supplier =
        SupplierInfo.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .businessRegistrationNumber(command.businessRegistrationNumber())
            .contactName(command.contactName())
            .contactEmail(command.contactEmail())
            .contactPhone(command.contactPhone())
            .address(command.address())
            .notes(command.notes())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    suppliers.put(id, supplier);
    return supplier;
  }

  @Override
  public SupplierInfo updateSupplier(
      Long id, UpdateSupplierCommand command, ServiceContext context) {
    SupplierInfo existing = suppliers.get(id);
    if (existing == null) return null;

    SupplierInfo updated =
        SupplierInfo.builder()
            .id(id)
            .code(existing.code())
            .name(command.name() != null ? command.name() : existing.name())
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
            .address(command.address() != null ? command.address() : existing.address())
            .notes(command.notes() != null ? command.notes() : existing.notes())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    suppliers.put(id, updated);
    return updated;
  }

  @Override
  public void deleteSupplier(Long id, ServiceContext context) {
    suppliers.remove(id);
  }

  @Override
  public List<SupplierHistoryInfo> getSupplierHistory(Long id, PageRequest page) {
    SupplierInfo supplier = suppliers.get(id);
    if (supplier == null) return List.of();

    return List.of(
        SupplierHistoryInfo.builder()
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
  public List<SupplierProductInfo> getSupplierProducts(Long id, PageRequest page) {
    return List.of(
        SupplierProductInfo.builder()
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
        SupplierProductInfo.builder()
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
  public SupplierProductInfo addSupplierProduct(
      Long id, AddSupplierProductCommand command, ServiceContext context) {
    return SupplierProductInfo.builder()
        .id(idGenerator.incrementAndGet())
        .supplierId(id)
        .productId(command.productId())
        .productCode("PRD" + command.productId())
        .productName("상품")
        .categoryName("기타")
        .baseUnitCode("EA")
        .supplierProductCode("SP-" + command.productId())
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
  public void removeSupplierProduct(Long id, Long productId, ServiceContext context) {
    // Mock: 제거 성공
  }
}
