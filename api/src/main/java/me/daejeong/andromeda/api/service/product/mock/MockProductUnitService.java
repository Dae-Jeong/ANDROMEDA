package me.daejeong.andromeda.api.service.product.mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.product.CreateProductUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitResponse;
import me.daejeong.andromeda.api.dto.response.product.UnitConversionResponse;
import me.daejeong.andromeda.api.service.product.ProductUnitService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockProductUnitService implements ProductUnitService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<ProductUnitResponse>> productUnits = new ConcurrentHashMap<>();

  public MockProductUnitService() {
    initMockData();
  }

  private void initMockData() {
    productUnits.put(
        1L,
        new ArrayList<>(
            List.of(
                ProductUnitResponse.builder()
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
                ProductUnitResponse.builder()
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
                ProductUnitResponse.builder()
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
  public List<ProductUnitResponse> getProductUnits(Long productId, RequestContext context) {
    return productUnits.getOrDefault(productId, List.of());
  }

  @Override
  public ProductUnitResponse addProductUnit(
      Long productId, CreateProductUnitRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    ProductUnitResponse unit =
        ProductUnitResponse.builder()
            .id(id)
            .productId(productId)
            .unitCode(request.unitCode())
            .unitName(getUnitName(request.unitCode()))
            .allowDecimal(false)
            .conversionRate(request.conversionRate())
            .isPrimary(request.isPrimary() != null ? request.isPrimary() : false)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    productUnits.computeIfAbsent(productId, k -> new ArrayList<>()).add(unit);
    return unit;
  }

  @Override
  public ProductUnitResponse updateProductUnit(
      Long productId, String unitCode, UpdateProductUnitRequest request, RequestContext context) {
    List<ProductUnitResponse> units = productUnits.get(productId);
    if (units == null) return null;

    for (int i = 0; i < units.size(); i++) {
      ProductUnitResponse u = units.get(i);
      if (u.unitCode().equals(unitCode)) {
        ProductUnitResponse updated =
            ProductUnitResponse.builder()
                .id(u.id())
                .productId(productId)
                .unitCode(unitCode)
                .unitName(u.unitName())
                .allowDecimal(u.allowDecimal())
                .conversionRate(
                    request.conversionRate() != null
                        ? request.conversionRate()
                        : u.conversionRate())
                .isPrimary(request.isPrimary() != null ? request.isPrimary() : u.isPrimary())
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
  public void deleteProductUnit(Long productId, String unitCode, RequestContext context) {
    List<ProductUnitResponse> units = productUnits.get(productId);
    if (units != null) {
      units.removeIf(u -> u.unitCode().equals(unitCode));
    }
  }

  @Override
  public List<ProductUnitHistoryResponse> getUnitHistory(
      Long productId, CursorPageRequest page, RequestContext context) {
    return List.of(
        ProductUnitHistoryResponse.builder()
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
  public UnitConversionResponse convertUnit(
      Long productId,
      String fromUnitCode,
      String toUnitCode,
      BigDecimal quantity,
      RequestContext context) {
    List<ProductUnitResponse> units = productUnits.get(productId);
    if (units == null) return null;

    ProductUnitResponse fromUnit =
        units.stream().filter(u -> u.unitCode().equals(fromUnitCode)).findFirst().orElse(null);
    ProductUnitResponse toUnit =
        units.stream().filter(u -> u.unitCode().equals(toUnitCode)).findFirst().orElse(null);

    if (fromUnit == null || toUnit == null) return null;

    // 변환: fromUnit -> 기본단위 -> toUnit
    BigDecimal baseQuantity = quantity.multiply(fromUnit.conversionRate());
    BigDecimal toQuantity =
        baseQuantity.divide(toUnit.conversionRate(), 4, BigDecimal.ROUND_HALF_UP);
    BigDecimal conversionRate =
        fromUnit.conversionRate().divide(toUnit.conversionRate(), 4, BigDecimal.ROUND_HALF_UP);

    return UnitConversionResponse.builder()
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
