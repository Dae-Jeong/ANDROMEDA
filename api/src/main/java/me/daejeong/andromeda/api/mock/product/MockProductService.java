package me.daejeong.andromeda.api.mock.product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import me.daejeong.andromeda.common.dto.product.BarcodeInfo;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CreateProductCommand;
import me.daejeong.andromeda.common.dto.product.ProductDetailInfo;
import me.daejeong.andromeda.common.dto.product.ProductHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.ProductInventorySummaryInfo;
import me.daejeong.andromeda.common.dto.product.ProductSearchCondition;
import me.daejeong.andromeda.common.dto.product.ProductUnitInfo;
import me.daejeong.andromeda.common.dto.product.UpdateProductCommand;
import me.daejeong.andromeda.common.service.product.ProductService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockProductService implements ProductService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, ProductDetailInfo> products = new ConcurrentHashMap<>();
  private final Map<Long, CategoryInfo> categories = new ConcurrentHashMap<>();

  public MockProductService() {
    initMockData();
  }

  private void initMockData() {
    // 카테고리 초기화
    categories.put(
        1L,
        CategoryInfo.builder()
            .id(1L)
            .code("ELEC")
            .name("전자제품")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    categories.put(
        2L,
        CategoryInfo.builder()
            .id(2L)
            .code("FOOD")
            .name("식품")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    categories.put(
        3L,
        CategoryInfo.builder()
            .id(3L)
            .code("OFFICE")
            .name("사무용품")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());

    CategoryInfo elecCategory = categories.get(1L);

    // 제품 초기화
    products.put(
        1L,
        ProductDetailInfo.builder()
            .id(1L)
            .code("PRD001")
            .name("노트북 A")
            .category(elecCategory)
            .baseUnitCode("EA")
            .baseUnitName("개")
            .description("고성능 노트북")
            .manufacturer("삼성전자")
            .origin("한국")
            .sku("SKU-001")
            .units(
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
                        .build()))
            .barcodes(
                List.of(
                    BarcodeInfo.builder()
                        .id(1L)
                        .productId(1L)
                        .barcode("8801234567890")
                        .barcodeType("EAN13")
                        .isPrimary(true)
                        .active(true)
                        .createdAt(LocalDateTime.now().minusDays(30))
                        .createdBy(1L)
                        .build()))
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());

    products.put(
        2L,
        ProductDetailInfo.builder()
            .id(2L)
            .code("PRD002")
            .name("마우스 B")
            .category(elecCategory)
            .baseUnitCode("EA")
            .baseUnitName("개")
            .description("무선 마우스")
            .manufacturer("로지텍")
            .origin("중국")
            .sku("SKU-002")
            .units(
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
                        .build()))
            .barcodes(
                List.of(
                    BarcodeInfo.builder()
                        .id(2L)
                        .productId(2L)
                        .barcode("8801234567891")
                        .barcodeType("EAN13")
                        .isPrimary(true)
                        .active(true)
                        .createdAt(LocalDateTime.now().minusDays(25))
                        .createdBy(1L)
                        .build()))
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(25))
            .createdBy(1L)
            .build());

    products.put(
        3L,
        ProductDetailInfo.builder()
            .id(3L)
            .code("PRD003")
            .name("키보드 C")
            .category(elecCategory)
            .baseUnitCode("EA")
            .baseUnitName("개")
            .description("기계식 키보드")
            .manufacturer("레오폴드")
            .origin("한국")
            .sku("SKU-003")
            .units(
                List.of(
                    ProductUnitInfo.builder()
                        .id(4L)
                        .productId(3L)
                        .unitCode("EA")
                        .unitName("개")
                        .allowDecimal(false)
                        .conversionRate(BigDecimal.ONE)
                        .isPrimary(true)
                        .createdAt(LocalDateTime.now().minusDays(20))
                        .createdBy(1L)
                        .build()))
            .barcodes(
                List.of(
                    BarcodeInfo.builder()
                        .id(3L)
                        .productId(3L)
                        .barcode("8801234567892")
                        .barcodeType("EAN13")
                        .isPrimary(true)
                        .active(true)
                        .createdAt(LocalDateTime.now().minusDays(20))
                        .createdBy(1L)
                        .build()))
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(20))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<ProductInfo> getProducts(ProductSearchCondition condition, PageRequest page) {
    return products.values().stream().map(this::toProductInfo).collect(Collectors.toList());
  }

  @Override
  public ProductDetailInfo getProduct(Long id) {
    return products.get(id);
  }

  @Override
  public ProductDetailInfo createProduct(CreateProductCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    CategoryInfo category =
        categories.getOrDefault(
            command.categoryId(),
            CategoryInfo.builder()
                .id(command.categoryId())
                .code("CAT")
                .name("카테고리")
                .active(true)
                .build());

    ProductDetailInfo product =
        ProductDetailInfo.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .category(category)
            .baseUnitCode(command.baseUnitCode())
            .baseUnitName(getUnitName(command.baseUnitCode()))
            .description(command.description())
            .manufacturer(command.manufacturer())
            .origin(command.origin())
            .sku(command.sku())
            .units(
                List.of(
                    ProductUnitInfo.builder()
                        .id(idGenerator.incrementAndGet())
                        .productId(id)
                        .unitCode(command.baseUnitCode())
                        .unitName(getUnitName(command.baseUnitCode()))
                        .allowDecimal(false)
                        .conversionRate(BigDecimal.ONE)
                        .isPrimary(true)
                        .createdAt(LocalDateTime.now())
                        .createdBy(context.userId())
                        .build()))
            .barcodes(List.of())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();

    products.put(id, product);
    return product;
  }

  @Override
  public ProductDetailInfo updateProduct(
      Long id, UpdateProductCommand command, ServiceContext context) {
    ProductDetailInfo existing = products.get(id);
    if (existing == null) return null;

    CategoryInfo category =
        command.categoryId() != null
            ? categories.getOrDefault(command.categoryId(), existing.category())
            : existing.category();

    ProductDetailInfo updated =
        ProductDetailInfo.builder()
            .id(id)
            .code(existing.code())
            .name(command.name() != null ? command.name() : existing.name())
            .category(category)
            .baseUnitCode(existing.baseUnitCode())
            .baseUnitName(existing.baseUnitName())
            .description(
                command.description() != null ? command.description() : existing.description())
            .manufacturer(
                command.manufacturer() != null ? command.manufacturer() : existing.manufacturer())
            .origin(command.origin() != null ? command.origin() : existing.origin())
            .sku(command.sku() != null ? command.sku() : existing.sku())
            .units(existing.units())
            .barcodes(existing.barcodes())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    products.put(id, updated);
    return updated;
  }

  @Override
  public void deleteProduct(Long id, ServiceContext context) {
    products.remove(id);
  }

  @Override
  public List<ProductHistoryInfo> getProductHistory(Long id, PageRequest page) {
    ProductDetailInfo product = products.get(id);
    if (product == null) return List.of();

    return List.of(
        ProductHistoryInfo.builder()
            .id(1L)
            .productId(id)
            .productCode(product.code())
            .productName(product.name())
            .categoryId(product.category() != null ? product.category().id() : null)
            .categoryName(product.category() != null ? product.category().name() : null)
            .description(product.description())
            .manufacturer(product.manufacturer())
            .origin(product.origin())
            .sku(product.sku())
            .validFrom(product.createdAt())
            .validTo(null)
            .changeReason("초기 생성")
            .changedBy(product.createdBy())
            .changedByName("admin")
            .build());
  }

  @Override
  public List<ProductInfo> searchProducts(String query, PageRequest page) {
    return products.values().stream()
        .filter(p -> p.name().contains(query) || p.code().contains(query))
        .map(this::toProductInfo)
        .collect(Collectors.toList());
  }

  @Override
  public ProductInventorySummaryInfo getInventorySummary(Long id) {
    ProductDetailInfo product = products.get(id);
    if (product == null) return null;

    return ProductInventorySummaryInfo.builder()
        .productId(id)
        .productCode(product.code())
        .productName(product.name())
        .baseUnitCode(product.baseUnitCode())
        .totalQuantity(BigDecimal.valueOf(100))
        .totalReservedQuantity(BigDecimal.valueOf(20))
        .totalAvailableQuantity(BigDecimal.valueOf(80))
        .totalInventoryValue(BigDecimal.valueOf(10000000))
        .lotCount(5)
        .expiringLotCount(1)
        .locationDetails(
            List.of(
                ProductInventorySummaryInfo.LocationInventoryDetail.builder()
                    .warehouseId(1L)
                    .warehouseCode("WH001")
                    .warehouseName("본사 창고")
                    .locationId(1L)
                    .locationCode("A-01-01")
                    .quantity(BigDecimal.valueOf(60))
                    .reservedQuantity(BigDecimal.valueOf(10))
                    .availableQuantity(BigDecimal.valueOf(50))
                    .lotCount(3)
                    .build(),
                ProductInventorySummaryInfo.LocationInventoryDetail.builder()
                    .warehouseId(2L)
                    .warehouseCode("WH002")
                    .warehouseName("부산 창고")
                    .locationId(5L)
                    .locationCode("B-01-01")
                    .quantity(BigDecimal.valueOf(40))
                    .reservedQuantity(BigDecimal.valueOf(10))
                    .availableQuantity(BigDecimal.valueOf(30))
                    .lotCount(2)
                    .build()))
        .build();
  }

  private ProductInfo toProductInfo(ProductDetailInfo detail) {
    return ProductInfo.builder()
        .id(detail.id())
        .code(detail.code())
        .name(detail.name())
        .category(detail.category())
        .baseUnitCode(detail.baseUnitCode())
        .baseUnitName(detail.baseUnitName())
        .description(detail.description())
        .manufacturer(detail.manufacturer())
        .origin(detail.origin())
        .sku(detail.sku())
        .active(detail.active())
        .createdAt(detail.createdAt())
        .createdBy(detail.createdBy())
        .updatedAt(detail.updatedAt())
        .updatedBy(detail.updatedBy())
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
