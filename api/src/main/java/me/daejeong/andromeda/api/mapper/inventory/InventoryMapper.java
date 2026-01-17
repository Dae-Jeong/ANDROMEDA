package me.daejeong.andromeda.api.mapper.inventory;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inventory.AdjustInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLocationRequest;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLotRequest;
import me.daejeong.andromeda.api.dto.request.inventory.CreateStockLevelRequest;
import me.daejeong.andromeda.api.dto.request.inventory.CreateWarehouseRequest;
import me.daejeong.andromeda.api.dto.request.inventory.MoveInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReleaseReserveRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReserveInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLocationRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLotRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateStockLevelRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateWarehouseRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LocationInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotResponse;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelHistoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelResponse;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.search.InventorySearchCriteria;
import me.daejeong.andromeda.api.dto.search.InventoryTransactionSearchCriteria;
import me.daejeong.andromeda.api.dto.search.LocationSearchCriteria;
import me.daejeong.andromeda.api.dto.search.LotSearchCriteria;
import me.daejeong.andromeda.api.dto.search.StockLevelSearchCriteria;
import me.daejeong.andromeda.api.dto.search.WarehouseSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.inventory.AdjustInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.CreateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.CreateLotCommand;
import me.daejeong.andromeda.common.dto.inventory.CreateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.CreateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.InventorySearchCondition;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.LotInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LotSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.MoveInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.ReleaseReserveCommand;
import me.daejeong.andromeda.common.dto.inventory.ReserveInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.StockLevelHistoryInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.UpdateLotCommand;
import me.daejeong.andromeda.common.dto.inventory.UpdateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.UpdateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.WarehouseInfo;
import me.daejeong.andromeda.common.dto.inventory.WarehouseSearchCondition;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Inventory API DTO <-> Service DTO 변환 매퍼 */
@Component
public class InventoryMapper {

  // ===== Request -> Command =====

  public AdjustInventoryCommand toCommand(AdjustInventoryRequest request) {
    return AdjustInventoryCommand.builder()
        .inventoryId(request.inventoryId())
        .adjustmentQuantity(request.adjustmentQuantity())
        .reason(request.reason())
        .notes(request.notes())
        .build();
  }

  public MoveInventoryCommand toCommand(MoveInventoryRequest request) {
    return MoveInventoryCommand.builder()
        .inventoryId(request.inventoryId())
        .quantity(request.quantity())
        .toLocationId(request.toLocationId())
        .reason(request.reason())
        .build();
  }

  public ReserveInventoryCommand toCommand(ReserveInventoryRequest request) {
    return ReserveInventoryCommand.builder()
        .inventoryId(request.inventoryId())
        .quantity(request.quantity())
        .referenceType(request.referenceType())
        .referenceId(request.referenceId())
        .build();
  }

  public ReleaseReserveCommand toCommand(ReleaseReserveRequest request) {
    return ReleaseReserveCommand.builder()
        .inventoryId(request.inventoryId())
        .quantity(request.quantity())
        .referenceType(request.referenceType())
        .referenceId(request.referenceId())
        .build();
  }

  public CreateLocationCommand toCommand(CreateLocationRequest request) {
    return CreateLocationCommand.builder()
        .warehouseId(request.warehouseId())
        .code(request.code())
        .name(request.name())
        .zone(request.zone())
        .aisle(request.aisle())
        .rack(request.rack())
        .level(request.level())
        .locationType(request.locationType())
        .description(request.description())
        .build();
  }

  public UpdateLocationCommand toCommand(UpdateLocationRequest request) {
    return UpdateLocationCommand.builder()
        .code(request.code())
        .name(request.name())
        .zone(request.zone())
        .aisle(request.aisle())
        .rack(request.rack())
        .level(request.level())
        .locationType(request.locationType())
        .description(request.description())
        .active(request.active())
        .build();
  }

  public CreateLotCommand toCommand(CreateLotRequest request) {
    return CreateLotCommand.builder()
        .productId(request.productId())
        .lotNumber(request.lotNumber())
        .manufactureDate(request.manufactureDate())
        .expirationDate(request.expirationDate())
        .supplierId(request.supplierId())
        .notes(request.notes())
        .build();
  }

  public UpdateLotCommand toCommand(UpdateLotRequest request) {
    return UpdateLotCommand.builder()
        .expirationDate(request.expirationDate())
        .notes(request.notes())
        .active(request.active())
        .build();
  }

  public CreateStockLevelCommand toCommand(CreateStockLevelRequest request) {
    return CreateStockLevelCommand.builder()
        .productId(request.productId())
        .locationId(request.locationId())
        .minQuantity(request.minQuantity())
        .maxQuantity(request.maxQuantity())
        .reorderPoint(request.reorderPoint())
        .reorderQuantity(request.reorderQuantity())
        .replenishmentStrategy(request.replenishmentStrategy())
        .build();
  }

  public UpdateStockLevelCommand toCommand(UpdateStockLevelRequest request) {
    return UpdateStockLevelCommand.builder()
        .minQuantity(request.minQuantity())
        .maxQuantity(request.maxQuantity())
        .reorderPoint(request.reorderPoint())
        .reorderQuantity(request.reorderQuantity())
        .replenishmentStrategy(request.replenishmentStrategy())
        .active(request.active())
        .build();
  }

  public CreateWarehouseCommand toCommand(CreateWarehouseRequest request) {
    return CreateWarehouseCommand.builder()
        .code(request.code())
        .name(request.name())
        .address(request.address())
        .description(request.description())
        .build();
  }

  public UpdateWarehouseCommand toCommand(UpdateWarehouseRequest request) {
    return UpdateWarehouseCommand.builder()
        .code(request.code())
        .name(request.name())
        .address(request.address())
        .description(request.description())
        .active(request.active())
        .build();
  }

  // ===== SearchCriteria -> SearchCondition =====

  public InventorySearchCondition toCondition(InventorySearchCriteria criteria) {
    return InventorySearchCondition.builder()
        .productId(criteria.productId())
        .productName(criteria.productName())
        .locationId(criteria.locationId())
        .lotId(criteria.lotId())
        .lowStock(criteria.lowStock())
        .availableOnly(criteria.availableOnly())
        .build();
  }

  public InventoryTransactionSearchCondition toCondition(
      InventoryTransactionSearchCriteria criteria) {
    return InventoryTransactionSearchCondition.builder()
        .transactionType(criteria.transactionType())
        .productId(criteria.productId())
        .lotId(criteria.lotId())
        .locationId(criteria.locationId())
        .referenceType(criteria.referenceType())
        .referenceId(criteria.referenceId())
        .transactedBy(criteria.transactedBy())
        .fromDate(criteria.fromDate())
        .toDate(criteria.toDate())
        .build();
  }

  public LocationSearchCondition toCondition(LocationSearchCriteria criteria) {
    return LocationSearchCondition.builder()
        .warehouseId(criteria.warehouseId())
        .code(criteria.code())
        .name(criteria.name())
        .locationType(criteria.locationType())
        .zone(criteria.zone())
        .active(criteria.active())
        .build();
  }

  public LotSearchCondition toCondition(LotSearchCriteria criteria) {
    return LotSearchCondition.builder()
        .productId(criteria.productId())
        .lotNumber(criteria.lotNumber())
        .supplierId(criteria.supplierId())
        .manufactureDateFrom(criteria.manufactureDateFrom())
        .manufactureDateTo(criteria.manufactureDateTo())
        .expiringWithin(criteria.expiringWithin())
        .active(criteria.active())
        .build();
  }

  public StockLevelSearchCondition toCondition(StockLevelSearchCriteria criteria) {
    return StockLevelSearchCondition.builder()
        .productId(criteria.productId())
        .locationId(criteria.locationId())
        .warehouseId(criteria.warehouseId())
        .reorderStrategy(criteria.reorderStrategy())
        .reorderNeeded(criteria.reorderNeeded())
        .active(criteria.active())
        .build();
  }

  public WarehouseSearchCondition toCondition(WarehouseSearchCriteria criteria) {
    return WarehouseSearchCondition.builder()
        .code(criteria.code())
        .name(criteria.name())
        .address(criteria.address())
        .active(criteria.active())
        .build();
  }

  // ===== Common Conversions =====

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Info -> Response =====

  public InventoryResponse toResponse(InventoryInfo info) {
    return InventoryResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .warehouseId(info.warehouseId())
        .warehouseName(info.warehouseName())
        .quantity(info.quantity())
        .reservedQuantity(info.reservedQuantity())
        .availableQuantity(info.availableQuantity())
        .baseUnit(info.baseUnit())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<InventoryResponse> toInventoryResponseList(List<InventoryInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public InventoryTransactionResponse toResponse(InventoryTransactionInfo info) {
    return InventoryTransactionResponse.builder()
        .id(info.id())
        .transactionType(info.transactionType())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .toLocationId(info.toLocationId())
        .toLocationCode(info.toLocationCode())
        .quantity(info.quantity())
        .beforeQuantity(info.beforeQuantity())
        .afterQuantity(info.afterQuantity())
        .unit(info.unit())
        .referenceType(info.referenceType())
        .referenceId(info.referenceId())
        .reason(info.reason())
        .transactedAt(info.transactedAt())
        .transactedBy(info.transactedBy())
        .transactedByName(info.transactedByName())
        .build();
  }

  public List<InventoryTransactionResponse> toInventoryTransactionResponseList(
      List<InventoryTransactionInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public LocationResponse toResponse(LocationInfo info) {
    return LocationResponse.builder()
        .id(info.id())
        .warehouseId(info.warehouseId())
        .warehouseName(info.warehouseName())
        .code(info.code())
        .name(info.name())
        .zone(info.zone())
        .aisle(info.aisle())
        .rack(info.rack())
        .level(info.level())
        .locationType(info.locationType())
        .description(info.description())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<LocationResponse> toLocationResponseList(List<LocationInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public LocationInventoryResponse toResponse(LocationInventoryInfo info) {
    return LocationInventoryResponse.builder()
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .locationName(info.locationName())
        .warehouseId(info.warehouseId())
        .warehouseCode(info.warehouseCode())
        .warehouseName(info.warehouseName())
        .totalQuantity(info.totalQuantity())
        .totalReservedQuantity(info.totalReservedQuantity())
        .totalAvailableQuantity(info.totalAvailableQuantity())
        .inventories(
            info.inventories().stream()
                .map(
                    d ->
                        LocationInventoryResponse.InventoryDetail.builder()
                            .inventoryId(d.inventoryId())
                            .productId(d.productId())
                            .productCode(d.productCode())
                            .productName(d.productName())
                            .baseUnitCode(d.baseUnitCode())
                            .lotId(d.lotId())
                            .lotNumber(d.lotNumber())
                            .manufactureDate(d.manufactureDate())
                            .expirationDate(d.expirationDate())
                            .daysUntilExpiration(d.daysUntilExpiration())
                            .quantity(d.quantity())
                            .reservedQuantity(d.reservedQuantity())
                            .availableQuantity(d.availableQuantity())
                            .build())
                .toList())
        .build();
  }

  public LotResponse toResponse(LotInfo info) {
    return LotResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .lotNumber(info.lotNumber())
        .manufactureDate(info.manufactureDate())
        .expirationDate(info.expirationDate())
        .supplierId(info.supplierId())
        .supplierName(info.supplierName())
        .notes(info.notes())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<LotResponse> toLotResponseList(List<LotInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public LotInventoryResponse toResponse(LotInventoryInfo info) {
    return LotInventoryResponse.builder()
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .baseUnitCode(info.baseUnitCode())
        .manufactureDate(info.manufactureDate())
        .expirationDate(info.expirationDate())
        .status(info.status())
        .totalQuantity(info.totalQuantity())
        .totalReservedQuantity(info.totalReservedQuantity())
        .totalAvailableQuantity(info.totalAvailableQuantity())
        .locations(
            info.locations().stream()
                .map(
                    d ->
                        LotInventoryResponse.LocationDetail.builder()
                            .inventoryId(d.inventoryId())
                            .warehouseId(d.warehouseId())
                            .warehouseCode(d.warehouseCode())
                            .warehouseName(d.warehouseName())
                            .locationId(d.locationId())
                            .locationCode(d.locationCode())
                            .quantity(d.quantity())
                            .reservedQuantity(d.reservedQuantity())
                            .availableQuantity(d.availableQuantity())
                            .build())
                .toList())
        .build();
  }

  public StockLevelResponse toResponse(StockLevelInfo info) {
    return StockLevelResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .minQuantity(info.minQuantity())
        .maxQuantity(info.maxQuantity())
        .reorderPoint(info.reorderPoint())
        .reorderQuantity(info.reorderQuantity())
        .replenishmentStrategy(info.replenishmentStrategy())
        .currentQuantity(info.currentQuantity())
        .currentAvailableQuantity(info.currentAvailableQuantity())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<StockLevelResponse> toStockLevelResponseList(List<StockLevelInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public StockLevelHistoryResponse toResponse(StockLevelHistoryInfo info) {
    return StockLevelHistoryResponse.builder()
        .id(info.id())
        .stockLevelId(info.stockLevelId())
        .changedField(info.changedField())
        .previousValue(info.previousValue())
        .newValue(info.newValue())
        .reason(info.reason())
        .changedAt(info.changedAt())
        .changedBy(info.changedBy())
        .changedByName(info.changedByName())
        .build();
  }

  public List<StockLevelHistoryResponse> toStockLevelHistoryResponseList(
      List<StockLevelHistoryInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public WarehouseResponse toResponse(WarehouseInfo info) {
    return WarehouseResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .address(info.address())
        .description(info.description())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<WarehouseResponse> toWarehouseResponseList(List<WarehouseInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }
}
