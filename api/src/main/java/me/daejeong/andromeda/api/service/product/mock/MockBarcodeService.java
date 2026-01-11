package me.daejeong.andromeda.api.service.product.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.product.CreateBarcodeRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateBarcodeRequest;
import me.daejeong.andromeda.api.dto.response.product.BarcodeResponse;
import me.daejeong.andromeda.api.dto.response.product.CategoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.service.product.BarcodeService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockBarcodeService implements BarcodeService {

  private final Map<String, ProductResponse> barcodeMap = new ConcurrentHashMap<>();
  private final Map<Long, List<BarcodeResponse>> productBarcodeMap = new ConcurrentHashMap<>();
  private final AtomicLong barcodeIdGenerator = new AtomicLong(1);

  public MockBarcodeService() {
    initMockData();
  }

  private void initMockData() {
    CategoryResponse elecCategory =
        CategoryResponse.builder().id(1L).code("ELEC").name("전자제품").active(true).build();

    barcodeMap.put(
        "8801234567890",
        ProductResponse.builder()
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
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());

    barcodeMap.put(
        "8801234567891",
        ProductResponse.builder()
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
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(25))
            .createdBy(1L)
            .build());

    barcodeMap.put(
        "8801234567892",
        ProductResponse.builder()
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
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(20))
            .createdBy(1L)
            .build());
  }

  @Override
  public ProductResponse getProductByBarcode(String barcode, RequestContext context) {
    return barcodeMap.get(barcode);
  }

  @Override
  public List<BarcodeResponse> getBarcodes(Long productId, RequestContext context) {
    return productBarcodeMap.getOrDefault(productId, new ArrayList<>());
  }

  @Override
  public BarcodeResponse createBarcode(
      Long productId, CreateBarcodeRequest request, RequestContext context) {
    BarcodeResponse barcode =
        BarcodeResponse.builder()
            .id(barcodeIdGenerator.getAndIncrement())
            .productId(productId)
            .barcode(request.barcode())
            .barcodeType(request.barcodeType())
            .isPrimary(request.isPrimary())
            .description(request.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();

    productBarcodeMap.computeIfAbsent(productId, k -> new ArrayList<>()).add(barcode);
    return barcode;
  }

  @Override
  public BarcodeResponse updateBarcode(
      Long productId, Long barcodeId, UpdateBarcodeRequest request, RequestContext context) {
    List<BarcodeResponse> barcodes = productBarcodeMap.get(productId);
    if (barcodes == null) {
      return null;
    }

    for (int i = 0; i < barcodes.size(); i++) {
      BarcodeResponse existing = barcodes.get(i);
      if (existing.id().equals(barcodeId)) {
        BarcodeResponse updated =
            BarcodeResponse.builder()
                .id(existing.id())
                .productId(existing.productId())
                .barcode(existing.barcode())
                .barcodeType(
                    request.barcodeType() != null ? request.barcodeType() : existing.barcodeType())
                .isPrimary(request.isPrimary() != null ? request.isPrimary() : existing.isPrimary())
                .description(
                    request.description() != null ? request.description() : existing.description())
                .active(request.active() != null ? request.active() : existing.active())
                .createdAt(existing.createdAt())
                .createdBy(existing.createdBy())
                .updatedAt(LocalDateTime.now())
                .updatedBy(context.userId())
                .build();
        barcodes.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteBarcode(Long productId, Long barcodeId, RequestContext context) {
    List<BarcodeResponse> barcodes = productBarcodeMap.get(productId);
    if (barcodes != null) {
      barcodes.removeIf(b -> b.id().equals(barcodeId));
    }
  }

  @Override
  public BarcodeResponse setPrimaryBarcode(Long productId, Long barcodeId, RequestContext context) {
    List<BarcodeResponse> barcodes = productBarcodeMap.get(productId);
    if (barcodes == null) {
      return null;
    }

    BarcodeResponse result = null;
    List<BarcodeResponse> updatedList = new ArrayList<>();

    for (BarcodeResponse barcode : barcodes) {
      boolean isPrimary = barcode.id().equals(barcodeId);
      BarcodeResponse updated =
          BarcodeResponse.builder()
              .id(barcode.id())
              .productId(barcode.productId())
              .barcode(barcode.barcode())
              .barcodeType(barcode.barcodeType())
              .isPrimary(isPrimary)
              .description(barcode.description())
              .active(barcode.active())
              .createdAt(barcode.createdAt())
              .createdBy(barcode.createdBy())
              .updatedAt(LocalDateTime.now())
              .updatedBy(context.userId())
              .build();
      updatedList.add(updated);
      if (isPrimary) {
        result = updated;
      }
    }

    productBarcodeMap.put(productId, updatedList);
    return result;
  }
}
