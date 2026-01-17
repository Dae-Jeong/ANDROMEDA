package me.daejeong.andromeda.api.mock.product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.product.CreateProductUnitCommand;
import me.daejeong.andromeda.common.dto.product.ProductUnitHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductUnitInfo;
import me.daejeong.andromeda.common.dto.product.UnitConversionInfo;
import me.daejeong.andromeda.common.dto.product.UpdateProductUnitCommand;
import me.daejeong.andromeda.common.service.product.ProductUnitService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockProductUnitService implements ProductUnitService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<ProductUnitInfo>> productUnits = new ConcurrentHashMap<>();

  public MockProductUnitService() {
    initMockData();
  }

  private void initMockData() {
    productUnits.put(
        1L,
        new ArrayList<>(
            List.of(
                ProductUnitInfo.builder()
                    .id(1L)
                    .productId(1L)
                    .unitCode("EA")
                    .unitName("개")
                    .allowDecimal(false)
                    .conversionRate(BigDecimal.ONE)
                    .isPrimary(true)
                    .createdAt(LocalDateTime.now().minusDays(30))
                    .createdBy(1L)
                    .build(),
                ProductUnitInfo.builder()
                    .id(2L)
                    .productId(1L)
                    .unitCode("BOX")
                    .unitName("박스")
                    .allowDecimal(false)
                    .conversionRate(BigDecimal.valueOf(10))
                    .isPrimary(false)
                    .createdAt(LocalDateTime.now().minusDays(30))
                    .createdBy(1L)
                    .build())));
    productUnits.put(
        2L,
        new ArrayList<>(
            List.of(
                ProductUnitInfo.builder()
                    .id(3L)
                    .productId(2L)
                    .unitCode("EA")
                    .unitName("개")
                    .allowDecimal(false)
                    .conversionRate(BigDecimal.ONE)
                    .isPrimary(true)
                    .createdAt(LocalDateTime.now().minusDays(25))
                    .createdBy(1L)
                    .build())));
  }

  @Override
  public List<ProductUnitInfo> getProductUnits(Long productId) {
    return productUnits.getOrDefault(productId, List.of());
  }

  @Override
  public ProductUnitInfo addProductUnit(
      Long productId, CreateProductUnitCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    ProductUnitInfo unit =
        ProductUnitInfo.builder()
            .id(id)
            .productId(productId)
            .unitCode(command.unitCode())
            .unitName(getUnitName(command.unitCode()))
            .allowDecimal(false)
            .conversionRate(command.conversionRate())
            .isPrimary(command.isPrimary() != null ? command.isPrimary() : false)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    productUnits.computeIfAbsent(productId, k -> new ArrayList<>()).add(unit);
    return unit;
  }

  @Override
  public ProductUnitInfo updateProductUnit(
      Long productId, String unitCode, UpdateProductUnitCommand command, ServiceContext context) {
    List<ProductUnitInfo> units = productUnits.get(productId);
    if (units == null) return null;

    for (int i = 0; i < units.size(); i++) {
      ProductUnitInfo u = units.get(i);
      if (u.unitCode().equals(unitCode)) {
        ProductUnitInfo updated =
            ProductUnitInfo.builder()
                .id(u.id())
                .productId(productId)
                .unitCode(unitCode)
                .unitName(u.unitName())
                .allowDecimal(u.allowDecimal())
                .conversionRate(
                    command.conversionRate() != null
                        ? command.conversionRate()
                        : u.conversionRate())
                .isPrimary(command.isPrimary() != null ? command.isPrimary() : u.isPrimary())
                .createdAt(u.createdAt())
                .createdBy(u.createdBy())
                .updatedAt(LocalDateTime.now())
                .updatedBy(context.userId())
                .build();
        units.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteProductUnit(Long productId, String unitCode, ServiceContext context) {
    List<ProductUnitInfo> units = productUnits.get(productId);
    if (units != null) {
      units.removeIf(u -> u.unitCode().equals(unitCode));
    }
  }

  @Override
  public List<ProductUnitHistoryInfo> getUnitHistory(Long productId, PageRequest page) {
    return List.of(
        ProductUnitHistoryInfo.builder()
            .id(1L)
            .productId(productId)
            .productCode("PRD001")
            .productName("노트북 A")
            .unitCode("BOX")
            .unitName("박스")
            .conversionRate(BigDecimal.valueOf(10))
            .validFrom(LocalDateTime.now().minusDays(30))
            .validTo(null)
            .changeReason("초기 설정")
            .changedBy(1L)
            .changedByName("admin")
            .build());
  }

  @Override
  public UnitConversionInfo convertUnit(
      Long productId, String fromUnitCode, String toUnitCode, BigDecimal quantity) {
    List<ProductUnitInfo> units = productUnits.get(productId);
    if (units == null) return null;

    ProductUnitInfo fromUnit =
        units.stream().filter(u -> u.unitCode().equals(fromUnitCode)).findFirst().orElse(null);
    ProductUnitInfo toUnit =
        units.stream().filter(u -> u.unitCode().equals(toUnitCode)).findFirst().orElse(null);

    if (fromUnit == null || toUnit == null) return null;

    // 변환: fromUnit -> 기본단위 -> toUnit
    BigDecimal baseQuantity = quantity.multiply(fromUnit.conversionRate());
    BigDecimal toQuantity = baseQuantity.divide(toUnit.conversionRate(), 4, RoundingMode.HALF_UP);
    BigDecimal conversionRate =
        fromUnit.conversionRate().divide(toUnit.conversionRate(), 4, RoundingMode.HALF_UP);

    return UnitConversionInfo.builder()
        .productId(productId)
        .fromUnitCode(fromUnitCode)
        .fromUnitName(fromUnit.unitName())
        .fromQuantity(quantity)
        .toUnitCode(toUnitCode)
        .toUnitName(toUnit.unitName())
        .toQuantity(toQuantity)
        .conversionRate(conversionRate)
        .build();
  }

  private String getUnitName(String unitCode) {
    return switch (unitCode) {
      case "EA" -> "개";
      case "KG" -> "킬로그램";
      case "G" -> "그램";
      case "L" -> "리터";
      case "BOX" -> "박스";
      default -> unitCode;
    };
  }
}
