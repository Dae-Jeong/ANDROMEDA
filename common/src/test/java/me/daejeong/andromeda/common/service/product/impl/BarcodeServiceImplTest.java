package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.BarcodeFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Barcode;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.dto.product.CreateBarcodeCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.BarcodeRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("BarcodeServiceImpl")
@ExtendWith(MockitoExtension.class)
class BarcodeServiceImplTest {

  @InjectMocks private BarcodeServiceImpl barcodeService;

  @Mock private BarcodeRepository barcodeRepository;
  @Mock private ProductRepository productRepository;

  private Product createProductWithId(Long id) {
    Product product = product();
    ReflectionTestUtils.setField(product, "id", id);
    return product;
  }

  private Barcode createBarcodeWithId(
      Long id, Product product, String barcodeValue, Boolean isPrimary) {
    Barcode barcode = barcode(product, barcodeValue, "EAN13", isPrimary);
    ReflectionTestUtils.setField(barcode, "id", id);
    return barcode;
  }

  @Nested
  @DisplayName("getProductByBarcode 메서드는")
  class GetProductByBarcode {

    /**
     * Given: 바코드 "8801234567890"에 해당하는 상품이 존재함 When: getProductByBarcode("8801234567890") 호출 Then:
     * 연결된 상품 정보 반환
     */
    @Test
    @DisplayName("존재하는 바코드로 조회하면 상품 정보를 반환한다")
    void success() {
      // given
      String barcodeValue = "8801234567890";
      Product product = createProductWithId(1L);
      Barcode barcode = primaryBarcode(product);

      given(barcodeRepository.findByBarcode(barcodeValue)).willReturn(Optional.of(barcode));

      // when
      var result = barcodeService.getProductByBarcode(barcodeValue);

      // then
      assertThat(result.code()).isEqualTo("PROD-001");
      assertThat(result.name()).isEqualTo("테스트 상품");
      then(barcodeRepository).should().findByBarcode(barcodeValue);
    }

    /**
     * Given: 바코드 "0000000000000"에 해당하는 상품이 존재하지 않음 When: getProductByBarcode("0000000000000") 호출
     * Then: PRODUCT_003 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 바코드로 조회하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      String barcodeValue = "0000000000000";
      given(barcodeRepository.findByBarcode(barcodeValue)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> barcodeService.getProductByBarcode(barcodeValue))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_003);
    }
  }

  @Nested
  @DisplayName("getBarcodes 메서드는")
  class GetBarcodes {

    /** Given: 상품 ID 1에 바코드 2개가 등록되어 있음 When: getBarcodes(1) 호출 Then: 바코드 목록 반환 */
    @Test
    @DisplayName("상품의 바코드 목록을 반환한다")
    void success() {
      // given
      Long productId = 1L;
      Product product = createProductWithId(productId);
      Barcode primary = createBarcodeWithId(1L, product, "8801234567890", true);
      Barcode secondary = createBarcodeWithId(2L, product, "8809876543210", false);

      given(productRepository.existsById(productId)).willReturn(true);
      given(barcodeRepository.findByProductId(productId)).willReturn(List.of(primary, secondary));

      // when
      var result = barcodeService.getBarcodes(productId);

      // then
      assertThat(result).hasSize(2);
      assertThat(result).extracting("barcode").containsExactly("8801234567890", "8809876543210");
    }

    /** Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: getBarcodes(999) 호출 Then: PRODUCT_001 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 상품의 바코드를 조회하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      given(productRepository.existsById(productId)).willReturn(false);

      // when & then
      assertThatThrownBy(() -> barcodeService.getBarcodes(productId))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }

  @Nested
  @DisplayName("createBarcode 메서드는")
  class CreateBarcode {

    /**
     * Given: 상품 ID 1이 존재하고 유효한 바코드 생성 커맨드 When: createBarcode(1, command, context) 호출 Then: 바코드가
     * 생성되고 상세 정보 반환
     */
    @Test
    @DisplayName("유효한 정보로 바코드를 생성한다")
    void success() {
      // given
      Long productId = 1L;
      CreateBarcodeCommand command = createBarcodeCommand();
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);

      given(productRepository.findById(productId)).willReturn(Optional.of(product));
      given(barcodeRepository.existsByBarcode(command.barcode())).willReturn(false);
      given(barcodeRepository.save(any(Barcode.class)))
          .willAnswer(
              invocation -> {
                Barcode saved = invocation.getArgument(0);
                ReflectionTestUtils.setField(saved, "id", 1L);
                return saved;
              });

      // when
      var result = barcodeService.createBarcode(productId, command, context);

      // then
      assertThat(result.barcode()).isEqualTo(command.barcode());
      assertThat(result.barcodeType()).isEqualTo(command.barcodeType());
      then(barcodeRepository).should().save(any(Barcode.class));
    }

    /** Given: 이미 존재하는 바코드 값으로 생성 시도 When: createBarcode() 호출 Then: PRODUCT_003 예외 발생 */
    @Test
    @DisplayName("중복된 바코드로 생성하면 예외가 발생한다")
    void duplicateBarcode_throwsException() {
      // given
      Long productId = 1L;
      CreateBarcodeCommand command = createBarcodeCommand();
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);

      given(productRepository.findById(productId)).willReturn(Optional.of(product));
      given(barcodeRepository.existsByBarcode(command.barcode())).willReturn(true);

      // when & then
      assertThatThrownBy(() -> barcodeService.createBarcode(productId, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_003);
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: createBarcode(999, ...) 호출 Then: PRODUCT_001 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품에 바코드를 생성하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      CreateBarcodeCommand command = createBarcodeCommand();
      ServiceContext context = adminContext();

      given(productRepository.findById(productId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> barcodeService.createBarcode(productId, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }

  @Nested
  @DisplayName("deleteBarcode 메서드는")
  class DeleteBarcode {

    /**
     * Given: 상품 ID 1에 바코드 ID 1이 등록되어 있음 When: deleteBarcode(1, 1, context) 호출 Then: 바코드가 비활성화됨
     * (active = false)
     */
    @Test
    @DisplayName("존재하는 바코드를 비활성화한다")
    void success() {
      // given
      Long productId = 1L;
      Long barcodeId = 1L;
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);
      Barcode barcode = createBarcodeWithId(barcodeId, product, "8801234567890", true);

      given(productRepository.existsById(productId)).willReturn(true);
      given(barcodeRepository.findById(barcodeId)).willReturn(Optional.of(barcode));

      // when
      barcodeService.deleteBarcode(productId, barcodeId, context);

      // then
      assertThat(barcode.getActive()).isFalse();
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: deleteBarcode(999, 1, context) 호출 Then: PRODUCT_001
     * 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품의 바코드를 삭제하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      Long barcodeId = 1L;
      ServiceContext context = adminContext();

      given(productRepository.existsById(productId)).willReturn(false);

      // when & then
      assertThatThrownBy(() -> barcodeService.deleteBarcode(productId, barcodeId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }

    /**
     * Given: 바코드 ID 999에 해당하는 바코드가 존재하지 않음 When: deleteBarcode(1, 999, context) 호출 Then:
     * PRODUCT_003 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 바코드를 삭제하면 예외가 발생한다")
    void barcodeNotFound_throwsException() {
      // given
      Long productId = 1L;
      Long barcodeId = 999L;
      ServiceContext context = adminContext();

      given(productRepository.existsById(productId)).willReturn(true);
      given(barcodeRepository.findById(barcodeId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> barcodeService.deleteBarcode(productId, barcodeId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_003);
    }

    /**
     * Given: 상품 ID 1에 등록되지 않은 바코드 (다른 상품의 바코드) When: deleteBarcode(1, barcodeId, context) 호출 Then:
     * PRODUCT_003 예외 발생
     */
    @Test
    @DisplayName("다른 상품의 바코드를 삭제하면 예외가 발생한다")
    void wrongProduct_throwsException() {
      // given
      Long productId = 1L;
      Long barcodeId = 1L;
      ServiceContext context = adminContext();
      Product otherProduct = createProductWithId(2L);
      Barcode barcode = createBarcodeWithId(barcodeId, otherProduct, "8801234567890", true);

      given(productRepository.existsById(productId)).willReturn(true);
      given(barcodeRepository.findById(barcodeId)).willReturn(Optional.of(barcode));

      // when & then
      assertThatThrownBy(() -> barcodeService.deleteBarcode(productId, barcodeId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_003);
    }
  }

  @Nested
  @DisplayName("setPrimaryBarcode 메서드는")
  class SetPrimaryBarcode {

    /**
     * Given: 상품 ID 1에 기존 주 바코드와 보조 바코드가 존재함 When: setPrimaryBarcode(1, 보조바코드ID, context) 호출 Then:
     * 기존 주 바코드 해제, 보조 바코드가 주 바코드로 설정
     */
    @Test
    @DisplayName("바코드를 주 바코드로 설정한다")
    void success() {
      // given
      Long productId = 1L;
      Long barcodeId = 2L;
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);
      Barcode existingPrimary = createBarcodeWithId(1L, product, "8801234567890", true);
      Barcode newPrimary = createBarcodeWithId(barcodeId, product, "8809876543210", false);

      given(productRepository.existsById(productId)).willReturn(true);
      given(barcodeRepository.findById(barcodeId)).willReturn(Optional.of(newPrimary));
      given(barcodeRepository.findByProductIdAndIsPrimaryTrue(productId))
          .willReturn(Optional.of(existingPrimary));

      // when
      var result = barcodeService.setPrimaryBarcode(productId, barcodeId, context);

      // then
      assertThat(result.isPrimary()).isTrue();
      assertThat(existingPrimary.getIsPrimary()).isFalse();
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: setPrimaryBarcode(999, 1, context) 호출 Then:
     * PRODUCT_001 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품의 바코드를 주 바코드로 설정하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      Long barcodeId = 1L;
      ServiceContext context = adminContext();

      given(productRepository.existsById(productId)).willReturn(false);

      // when & then
      assertThatThrownBy(() -> barcodeService.setPrimaryBarcode(productId, barcodeId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }
}
