package me.daejeong.andromeda.api.service.product.mock;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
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
}
