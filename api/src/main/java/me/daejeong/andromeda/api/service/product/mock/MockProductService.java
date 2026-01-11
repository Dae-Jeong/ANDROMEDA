package me.daejeong.andromeda.api.service.product.mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import me.daejeong.andromeda.api.dto.request.product.CreateProductRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductRequest;
import me.daejeong.andromeda.api.dto.response.product.BarcodeResponse;
import me.daejeong.andromeda.api.dto.response.product.CategoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductDetailResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductInventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitResponse;
import me.daejeong.andromeda.api.dto.search.ProductSearchCriteria;
import me.daejeong.andromeda.api.service.product.ProductService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockProductService implements ProductService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, ProductDetailResponse> products = new ConcurrentHashMap<>();
  private final Map<Long, CategoryResponse> categories = new ConcurrentHashMap<>();

  public MockProductService() {
    initMockData();
  }

  private void initMockData() {
    // 카테고리 초기화
    categories.put(
        1L,
        CategoryResponse.builder()
            .id(1L)
            .code("ELEC")
            .name("전자제품")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    categories.put(
        2L,
        CategoryResponse.builder()
            .id(2L)
            .code("FOOD")
            .name("식품")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    categories.put(
        3L,
        CategoryResponse.builder()
            .id(3L)
            .code("OFFICE")
            .name("사무용품")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());

    CategoryResponse elecCategory = categories.get(1L);

    // 제품 초기화
    products.put(
        1L,
        ProductDetailResponse.builder()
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
                        .build()))
            .barcodes(
                List.of(
                    BarcodeResponse.builder()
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
        ProductDetailResponse.builder()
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
                        .build()))
            .barcodes(
                List.of(
                    BarcodeResponse.builder()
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
        ProductDetailResponse.builder()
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
                    ProductUnitResponse.builder()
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
                    BarcodeResponse.builder()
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
  public List<ProductResponse> getProducts(
      ProductSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return products.values().stream().map(this::toProductResponse).collect(Collectors.toList());
  }

  @Override
  public ProductDetailResponse getProduct(Long id, RequestContext context) {
    return products.get(id);
  }

  @Override
  public ProductDetailResponse createProduct(CreateProductRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    CategoryResponse category =
        categories.getOrDefault(
            request.categoryId(),
            CategoryResponse.builder()
                .id(request.categoryId())
                .code("CAT")
                .name("카테고리")
                .active(true)
                .build());

    ProductDetailResponse product =
        ProductDetailResponse.builder()
            .id(id)
            .code(request.code())
            .name(request.name())
            .category(category)
            .baseUnitCode(request.baseUnitCode())
            .baseUnitName(getUnitName(request.baseUnitCode()))
            .description(request.description())
            .manufacturer(request.manufacturer())
            .origin(request.origin())
            .sku(request.sku())
            .units(
                List.of(
                    ProductUnitResponse.builder()
                        .id(idGenerator.incrementAndGet())
                        .productId(id)
                        .unitCode(request.baseUnitCode())
                        .unitName(getUnitName(request.baseUnitCode()))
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
  public ProductDetailResponse updateProduct(
      Long id, UpdateProductRequest request, RequestContext context) {
    ProductDetailResponse existing = products.get(id);
    if (existing == null) return null;

    CategoryResponse category =
        request.categoryId() != null
            ? categories.getOrDefault(request.categoryId(), existing.category())
            : existing.category();

    ProductDetailResponse updated =
        ProductDetailResponse.builder()
            .id(id)
            .code(existing.code())
            .name(request.name() != null ? request.name() : existing.name())
            .category(category)
            .baseUnitCode(existing.baseUnitCode())
            .baseUnitName(existing.baseUnitName())
            .description(
                request.description() != null ? request.description() : existing.description())
            .manufacturer(
                request.manufacturer() != null ? request.manufacturer() : existing.manufacturer())
            .origin(request.origin() != null ? request.origin() : existing.origin())
            .sku(request.sku() != null ? request.sku() : existing.sku())
            .units(existing.units())
            .barcodes(existing.barcodes())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    products.put(id, updated);
    return updated;
  }

  @Override
  public void deleteProduct(Long id, RequestContext context) {
    products.remove(id);
  }

  @Override
  public List<ProductHistoryResponse> getProductHistory(
      Long id, CursorPageRequest page, RequestContext context) {
    ProductDetailResponse product = products.get(id);
    if (product == null) return List.of();

    return List.of(
        ProductHistoryResponse.builder()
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
  public List<ProductResponse> searchProducts(
      String query, CursorPageRequest page, RequestContext context) {
    return products.values().stream()
        .filter(p -> p.name().contains(query) || p.code().contains(query))
        .map(this::toProductResponse)
        .collect(Collectors.toList());
  }

  @Override
  public ProductInventorySummaryResponse getInventorySummary(Long id, RequestContext context) {
    ProductDetailResponse product = products.get(id);
    if (product == null) return null;

    return ProductInventorySummaryResponse.builder()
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
                ProductInventorySummaryResponse.LocationInventoryDetail.builder()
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
                ProductInventorySummaryResponse.LocationInventoryDetail.builder()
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

  private ProductResponse toProductResponse(ProductDetailResponse detail) {
    return ProductResponse.builder()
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
