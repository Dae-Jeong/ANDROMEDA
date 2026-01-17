package me.daejeong.andromeda.api.mock.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.product.BarcodeInfo;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CreateBarcodeCommand;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.UpdateBarcodeCommand;
import me.daejeong.andromeda.common.service.product.BarcodeService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockBarcodeService implements BarcodeService {

  private final Map<String, ProductInfo> barcodeMap = new ConcurrentHashMap<>();
  private final Map<Long, List<BarcodeInfo>> productBarcodeMap = new ConcurrentHashMap<>();
  private final AtomicLong barcodeIdGenerator = new AtomicLong(1);

  public MockBarcodeService() {
    initMockData();
  }

  private void initMockData() {
    CategoryInfo elecCategory =
        CategoryInfo.builder().id(1L).code("ELEC").name("전자제품").active(true).build();

    barcodeMap.put(
        "8801234567890",
        ProductInfo.builder()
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
        ProductInfo.builder()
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
        ProductInfo.builder()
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
  public ProductInfo getProductByBarcode(String barcode) {
    return barcodeMap.get(barcode);
  }

  @Override
  public List<BarcodeInfo> getBarcodes(Long productId) {
    return productBarcodeMap.getOrDefault(productId, new ArrayList<>());
  }

  @Override
  public BarcodeInfo createBarcode(
      Long productId, CreateBarcodeCommand command, ServiceContext context) {
    BarcodeInfo barcode =
        BarcodeInfo.builder()
            .id(barcodeIdGenerator.getAndIncrement())
            .productId(productId)
            .barcode(command.barcode())
            .barcodeType(command.barcodeType())
            .isPrimary(command.isPrimary())
            .description(command.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();

    productBarcodeMap.computeIfAbsent(productId, k -> new ArrayList<>()).add(barcode);
    return barcode;
  }

  @Override
  public BarcodeInfo updateBarcode(
      Long productId, Long barcodeId, UpdateBarcodeCommand command, ServiceContext context) {
    List<BarcodeInfo> barcodes = productBarcodeMap.get(productId);
    if (barcodes == null) {
      return null;
    }

    for (int i = 0; i < barcodes.size(); i++) {
      BarcodeInfo existing = barcodes.get(i);
      if (existing.id().equals(barcodeId)) {
        BarcodeInfo updated =
            BarcodeInfo.builder()
                .id(existing.id())
                .productId(existing.productId())
                .barcode(existing.barcode())
                .barcodeType(
                    command.barcodeType() != null ? command.barcodeType() : existing.barcodeType())
                .isPrimary(command.isPrimary() != null ? command.isPrimary() : existing.isPrimary())
                .description(
                    command.description() != null ? command.description() : existing.description())
                .active(command.active() != null ? command.active() : existing.active())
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
  public void deleteBarcode(Long productId, Long barcodeId, ServiceContext context) {
    List<BarcodeInfo> barcodes = productBarcodeMap.get(productId);
    if (barcodes != null) {
      barcodes.removeIf(b -> b.id().equals(barcodeId));
    }
  }

  @Override
  public BarcodeInfo setPrimaryBarcode(Long productId, Long barcodeId, ServiceContext context) {
    List<BarcodeInfo> barcodes = productBarcodeMap.get(productId);
    if (barcodes == null) {
      return null;
    }

    BarcodeInfo result = null;
    List<BarcodeInfo> updatedList = new ArrayList<>();

    for (BarcodeInfo barcode : barcodes) {
      boolean isPrimary = barcode.id().equals(barcodeId);
      BarcodeInfo updated =
          BarcodeInfo.builder()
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
