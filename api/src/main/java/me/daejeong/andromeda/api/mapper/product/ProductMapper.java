package me.daejeong.andromeda.api.mapper.product;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.product.CreateBarcodeRequest;
import me.daejeong.andromeda.api.dto.request.product.CreateCategoryRequest;
import me.daejeong.andromeda.api.dto.request.product.CreateProductRequest;
import me.daejeong.andromeda.api.dto.request.product.CreateProductUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.CreateUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateBarcodeRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateCategoryRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.BarcodeResponse;
import me.daejeong.andromeda.api.dto.response.product.CategoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductDetailResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductInventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitResponse;
import me.daejeong.andromeda.api.dto.response.product.UnitConversionResponse;
import me.daejeong.andromeda.api.dto.response.product.UnitResponse;
import me.daejeong.andromeda.api.dto.search.CategorySearchCriteria;
import me.daejeong.andromeda.api.dto.search.ProductSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.product.BarcodeInfo;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CategorySearchCondition;
import me.daejeong.andromeda.common.dto.product.CreateBarcodeCommand;
import me.daejeong.andromeda.common.dto.product.CreateCategoryCommand;
import me.daejeong.andromeda.common.dto.product.CreateProductCommand;
import me.daejeong.andromeda.common.dto.product.CreateProductUnitCommand;
import me.daejeong.andromeda.common.dto.product.CreateUnitCommand;
import me.daejeong.andromeda.common.dto.product.ProductDetailInfo;
import me.daejeong.andromeda.common.dto.product.ProductHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.ProductInventorySummaryInfo;
import me.daejeong.andromeda.common.dto.product.ProductSearchCondition;
import me.daejeong.andromeda.common.dto.product.ProductUnitHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductUnitInfo;
import me.daejeong.andromeda.common.dto.product.UnitConversionInfo;
import me.daejeong.andromeda.common.dto.product.UnitInfo;
import me.daejeong.andromeda.common.dto.product.UpdateBarcodeCommand;
import me.daejeong.andromeda.common.dto.product.UpdateCategoryCommand;
import me.daejeong.andromeda.common.dto.product.UpdateProductCommand;
import me.daejeong.andromeda.common.dto.product.UpdateProductUnitCommand;
import me.daejeong.andromeda.common.dto.product.UpdateUnitCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Product API DTO ↔ Service DTO 변환 매퍼 */
@Component
public class ProductMapper {

  // ===== Request → Command =====

  public CreateProductCommand toCommand(CreateProductRequest request) {
    return CreateProductCommand.builder()
        .code(request.code())
        .name(request.name())
        .categoryId(request.categoryId())
        .baseUnitCode(request.baseUnitCode())
        .description(request.description())
        .manufacturer(request.manufacturer())
        .origin(request.origin())
        .sku(request.sku())
        .build();
  }

  public UpdateProductCommand toCommand(UpdateProductRequest request) {
    return UpdateProductCommand.builder()
        .name(request.name())
        .categoryId(request.categoryId())
        .description(request.description())
        .manufacturer(request.manufacturer())
        .origin(request.origin())
        .sku(request.sku())
        .active(request.active())
        .build();
  }

  public ProductSearchCondition toCondition(ProductSearchCriteria criteria) {
    return ProductSearchCondition.builder()
        .name(criteria.name())
        .code(criteria.code())
        .barcode(criteria.barcode())
        .categoryId(criteria.categoryId())
        .supplierId(criteria.supplierId())
        .active(criteria.active())
        .build();
  }

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Info → Response =====

  public ProductResponse toResponse(ProductInfo info) {
    return ProductResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .category(toResponse(info.category()))
        .baseUnitCode(info.baseUnitCode())
        .baseUnitName(info.baseUnitName())
        .description(info.description())
        .manufacturer(info.manufacturer())
        .origin(info.origin())
        .sku(info.sku())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<ProductResponse> toResponseList(List<ProductInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public ProductDetailResponse toDetailResponse(ProductDetailInfo info) {
    if (info == null) return null;
    return ProductDetailResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .category(toResponse(info.category()))
        .baseUnitCode(info.baseUnitCode())
        .baseUnitName(info.baseUnitName())
        .description(info.description())
        .manufacturer(info.manufacturer())
        .origin(info.origin())
        .sku(info.sku())
        .units(info.units() != null ? info.units().stream().map(this::toResponse).toList() : null)
        .barcodes(
            info.barcodes() != null
                ? info.barcodes().stream().map(this::toResponse).toList()
                : null)
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public CategoryResponse toResponse(CategoryInfo info) {
    if (info == null) return null;
    return CategoryResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .parentCategoryId(info.parentCategoryId())
        .parentCategoryName(info.parentCategoryName())
        .description(info.description())
        .active(info.active())
        .children(
            info.children() != null
                ? info.children().stream().map(this::toResponse).toList()
                : null)
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public ProductUnitResponse toResponse(ProductUnitInfo info) {
    return ProductUnitResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .unitCode(info.unitCode())
        .unitName(info.unitName())
        .allowDecimal(info.allowDecimal())
        .conversionRate(info.conversionRate())
        .isPrimary(info.isPrimary())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public BarcodeResponse toResponse(BarcodeInfo info) {
    return BarcodeResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .barcode(info.barcode())
        .barcodeType(info.barcodeType())
        .isPrimary(info.isPrimary())
        .description(info.description())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public ProductHistoryResponse toResponse(ProductHistoryInfo info) {
    return ProductHistoryResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .categoryId(info.categoryId())
        .categoryName(info.categoryName())
        .description(info.description())
        .manufacturer(info.manufacturer())
        .origin(info.origin())
        .sku(info.sku())
        .validFrom(info.validFrom())
        .validTo(info.validTo())
        .changeReason(info.changeReason())
        .changedBy(info.changedBy())
        .changedByName(info.changedByName())
        .build();
  }

  public List<ProductHistoryResponse> toHistoryResponseList(List<ProductHistoryInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public ProductInventorySummaryResponse toResponse(ProductInventorySummaryInfo info) {
    if (info == null) return null;
    return ProductInventorySummaryResponse.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .baseUnitCode(info.baseUnitCode())
        .totalQuantity(info.totalQuantity())
        .totalReservedQuantity(info.totalReservedQuantity())
        .totalAvailableQuantity(info.totalAvailableQuantity())
        .totalInventoryValue(info.totalInventoryValue())
        .lotCount(info.lotCount())
        .expiringLotCount(info.expiringLotCount())
        .locationDetails(
            info.locationDetails() != null
                ? info.locationDetails().stream().map(this::toResponse).toList()
                : null)
        .build();
  }

  private ProductInventorySummaryResponse.LocationInventoryDetail toResponse(
      ProductInventorySummaryInfo.LocationInventoryDetail info) {
    return ProductInventorySummaryResponse.LocationInventoryDetail.builder()
        .warehouseId(info.warehouseId())
        .warehouseCode(info.warehouseCode())
        .warehouseName(info.warehouseName())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .quantity(info.quantity())
        .reservedQuantity(info.reservedQuantity())
        .availableQuantity(info.availableQuantity())
        .lotCount(info.lotCount())
        .build();
  }

  // ===== Category Request → Command =====

  public CreateCategoryCommand toCommand(CreateCategoryRequest request) {
    return CreateCategoryCommand.builder()
        .code(request.code())
        .name(request.name())
        .parentCategoryId(request.parentCategoryId())
        .description(request.description())
        .build();
  }

  public UpdateCategoryCommand toCommand(UpdateCategoryRequest request) {
    return UpdateCategoryCommand.builder()
        .name(request.name())
        .parentCategoryId(request.parentCategoryId())
        .description(request.description())
        .active(request.active())
        .build();
  }

  public CategorySearchCondition toCondition(CategorySearchCriteria criteria) {
    return CategorySearchCondition.builder()
        .code(criteria.code())
        .name(criteria.name())
        .parentId(criteria.parentId())
        .rootOnly(criteria.rootOnly())
        .active(criteria.active())
        .build();
  }

  public List<CategoryResponse> toCategoryResponseList(List<CategoryInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Barcode Request → Command =====

  public CreateBarcodeCommand toCommand(CreateBarcodeRequest request) {
    return CreateBarcodeCommand.builder()
        .barcode(request.barcode())
        .barcodeType(request.barcodeType())
        .isPrimary(request.isPrimary())
        .description(request.description())
        .build();
  }

  public UpdateBarcodeCommand toCommand(UpdateBarcodeRequest request) {
    return UpdateBarcodeCommand.builder()
        .barcodeType(request.barcodeType())
        .isPrimary(request.isPrimary())
        .description(request.description())
        .active(request.active())
        .build();
  }

  public List<BarcodeResponse> toBarcodeResponseList(List<BarcodeInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== ProductUnit Request → Command =====

  public CreateProductUnitCommand toCommand(CreateProductUnitRequest request) {
    return CreateProductUnitCommand.builder()
        .unitCode(request.unitCode())
        .conversionRate(request.conversionRate())
        .isPrimary(request.isPrimary())
        .build();
  }

  public UpdateProductUnitCommand toCommand(UpdateProductUnitRequest request) {
    return UpdateProductUnitCommand.builder()
        .conversionRate(request.conversionRate())
        .isPrimary(request.isPrimary())
        .build();
  }

  public List<ProductUnitResponse> toProductUnitResponseList(List<ProductUnitInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public ProductUnitHistoryResponse toResponse(ProductUnitHistoryInfo info) {
    return ProductUnitHistoryResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .unitCode(info.unitCode())
        .unitName(info.unitName())
        .conversionRate(info.conversionRate())
        .validFrom(info.validFrom())
        .validTo(info.validTo())
        .changeReason(info.changeReason())
        .changedBy(info.changedBy())
        .changedByName(info.changedByName())
        .build();
  }

  public List<ProductUnitHistoryResponse> toProductUnitHistoryResponseList(
      List<ProductUnitHistoryInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public UnitConversionResponse toResponse(UnitConversionInfo info) {
    if (info == null) return null;
    return UnitConversionResponse.builder()
        .productId(info.productId())
        .fromUnitCode(info.fromUnitCode())
        .fromUnitName(info.fromUnitName())
        .fromQuantity(info.fromQuantity())
        .toUnitCode(info.toUnitCode())
        .toUnitName(info.toUnitName())
        .toQuantity(info.toQuantity())
        .conversionRate(info.conversionRate())
        .build();
  }

  // ===== Unit Request → Command =====

  public CreateUnitCommand toCommand(CreateUnitRequest request) {
    return CreateUnitCommand.builder()
        .code(request.code())
        .name(request.name())
        .allowDecimal(request.allowDecimal())
        .description(request.description())
        .build();
  }

  public UpdateUnitCommand toCommand(UpdateUnitRequest request) {
    return UpdateUnitCommand.builder()
        .name(request.name())
        .allowDecimal(request.allowDecimal())
        .description(request.description())
        .active(request.active())
        .build();
  }

  public UnitResponse toResponse(UnitInfo info) {
    if (info == null) return null;
    return UnitResponse.builder()
        .code(info.code())
        .name(info.name())
        .allowDecimal(info.allowDecimal())
        .description(info.description())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<UnitResponse> toUnitResponseList(List<UnitInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }
}
