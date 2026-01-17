package me.daejeong.andromeda.api.mapper.partner;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.partner.AddSupplierProductRequest;
import me.daejeong.andromeda.api.dto.request.partner.CreateCustomerRequest;
import me.daejeong.andromeda.api.dto.request.partner.CreateSupplierRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateCustomerRequest;
import me.daejeong.andromeda.api.dto.request.partner.UpdateSupplierRequest;
import me.daejeong.andromeda.api.dto.response.partner.CustomerHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerResponse;
import me.daejeong.andromeda.api.dto.response.partner.CustomerSalesSummaryResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierHistoryResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierProductResponse;
import me.daejeong.andromeda.api.dto.response.partner.SupplierResponse;
import me.daejeong.andromeda.api.dto.search.CustomerSearchCriteria;
import me.daejeong.andromeda.api.dto.search.SupplierSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.partner.AddSupplierProductCommand;
import me.daejeong.andromeda.common.dto.partner.CreateCustomerCommand;
import me.daejeong.andromeda.common.dto.partner.CreateSupplierCommand;
import me.daejeong.andromeda.common.dto.partner.CustomerHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSalesSummaryInfo;
import me.daejeong.andromeda.common.dto.partner.CustomerSearchCondition;
import me.daejeong.andromeda.common.dto.partner.SupplierHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierProductInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateCustomerCommand;
import me.daejeong.andromeda.common.dto.partner.UpdateSupplierCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Partner API DTO ↔ Service DTO 변환 매퍼 */
@Component
public class PartnerMapper {

  // ===== Request → Command (Supplier) =====

  public CreateSupplierCommand toCommand(CreateSupplierRequest request) {
    return CreateSupplierCommand.builder()
        .code(request.code())
        .name(request.name())
        .businessRegistrationNumber(request.businessRegistrationNumber())
        .contactName(request.contactName())
        .contactEmail(request.contactEmail())
        .contactPhone(request.contactPhone())
        .address(request.address())
        .notes(request.notes())
        .build();
  }

  public UpdateSupplierCommand toCommand(UpdateSupplierRequest request) {
    return UpdateSupplierCommand.builder()
        .name(request.name())
        .businessRegistrationNumber(request.businessRegistrationNumber())
        .contactName(request.contactName())
        .contactEmail(request.contactEmail())
        .contactPhone(request.contactPhone())
        .address(request.address())
        .notes(request.notes())
        .active(request.active())
        .build();
  }

  public AddSupplierProductCommand toCommand(AddSupplierProductRequest request) {
    return AddSupplierProductCommand.builder().productId(request.productId()).build();
  }

  public SupplierSearchCondition toCondition(SupplierSearchCriteria criteria) {
    return SupplierSearchCondition.builder()
        .name(criteria.name())
        .code(criteria.code())
        .businessNumber(criteria.businessNumber())
        .contactName(criteria.contactName())
        .active(criteria.active())
        .build();
  }

  // ===== Request → Command (Customer) =====

  public CreateCustomerCommand toCommand(CreateCustomerRequest request) {
    return CreateCustomerCommand.builder()
        .code(request.code())
        .name(request.name())
        .customerType(request.customerType())
        .businessRegistrationNumber(request.businessRegistrationNumber())
        .contactName(request.contactName())
        .contactEmail(request.contactEmail())
        .contactPhone(request.contactPhone())
        .shippingAddress(request.shippingAddress())
        .billingAddress(request.billingAddress())
        .notes(request.notes())
        .build();
  }

  public UpdateCustomerCommand toCommand(UpdateCustomerRequest request) {
    return UpdateCustomerCommand.builder()
        .name(request.name())
        .customerType(request.customerType())
        .businessRegistrationNumber(request.businessRegistrationNumber())
        .contactName(request.contactName())
        .contactEmail(request.contactEmail())
        .contactPhone(request.contactPhone())
        .shippingAddress(request.shippingAddress())
        .billingAddress(request.billingAddress())
        .notes(request.notes())
        .active(request.active())
        .build();
  }

  public CustomerSearchCondition toCondition(CustomerSearchCriteria criteria) {
    return CustomerSearchCondition.builder()
        .name(criteria.name())
        .code(criteria.code())
        .businessNumber(criteria.businessNumber())
        .contactName(criteria.contactName())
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

  // ===== Info → Response (Supplier) =====

  public SupplierResponse toResponse(SupplierInfo info) {
    return SupplierResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .businessRegistrationNumber(info.businessRegistrationNumber())
        .contactName(info.contactName())
        .contactEmail(info.contactEmail())
        .contactPhone(info.contactPhone())
        .address(info.address())
        .notes(info.notes())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<SupplierResponse> toSupplierResponseList(List<SupplierInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public SupplierHistoryResponse toResponse(SupplierHistoryInfo info) {
    return SupplierHistoryResponse.builder()
        .id(info.id())
        .supplierId(info.supplierId())
        .supplierCode(info.supplierCode())
        .supplierName(info.supplierName())
        .businessRegistrationNumber(info.businessRegistrationNumber())
        .contactName(info.contactName())
        .contactEmail(info.contactEmail())
        .contactPhone(info.contactPhone())
        .address(info.address())
        .notes(info.notes())
        .validFrom(info.validFrom())
        .validTo(info.validTo())
        .changeReason(info.changeReason())
        .changedBy(info.changedBy())
        .changedByName(info.changedByName())
        .build();
  }

  public List<SupplierHistoryResponse> toSupplierHistoryResponseList(
      List<SupplierHistoryInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public SupplierProductResponse toResponse(SupplierProductInfo info) {
    return SupplierProductResponse.builder()
        .id(info.id())
        .supplierId(info.supplierId())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .categoryName(info.categoryName())
        .baseUnitCode(info.baseUnitCode())
        .supplierProductCode(info.supplierProductCode())
        .unitPrice(info.unitPrice())
        .supplyUnit(info.supplyUnit())
        .minimumOrderQuantity(info.minimumOrderQuantity())
        .leadTimeDays(info.leadTimeDays())
        .active(info.active())
        .notes(info.notes())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<SupplierProductResponse> toSupplierProductResponseList(
      List<SupplierProductInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info → Response (Customer) =====

  public CustomerResponse toResponse(CustomerInfo info) {
    return CustomerResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .customerType(info.customerType())
        .businessRegistrationNumber(info.businessRegistrationNumber())
        .contactName(info.contactName())
        .contactEmail(info.contactEmail())
        .contactPhone(info.contactPhone())
        .shippingAddress(info.shippingAddress())
        .billingAddress(info.billingAddress())
        .notes(info.notes())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<CustomerResponse> toCustomerResponseList(List<CustomerInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public CustomerHistoryResponse toResponse(CustomerHistoryInfo info) {
    return CustomerHistoryResponse.builder()
        .id(info.id())
        .customerId(info.customerId())
        .customerCode(info.customerCode())
        .customerName(info.customerName())
        .customerType(info.customerType())
        .businessRegistrationNumber(info.businessRegistrationNumber())
        .contactName(info.contactName())
        .contactEmail(info.contactEmail())
        .contactPhone(info.contactPhone())
        .shippingAddress(info.shippingAddress())
        .billingAddress(info.billingAddress())
        .notes(info.notes())
        .validFrom(info.validFrom())
        .validTo(info.validTo())
        .changeReason(info.changeReason())
        .changedBy(info.changedBy())
        .changedByName(info.changedByName())
        .build();
  }

  public List<CustomerHistoryResponse> toCustomerHistoryResponseList(
      List<CustomerHistoryInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public CustomerSalesSummaryResponse toResponse(CustomerSalesSummaryInfo info) {
    return CustomerSalesSummaryResponse.builder()
        .customerId(info.customerId())
        .customerCode(info.customerCode())
        .customerName(info.customerName())
        .totalOrderCount(info.totalOrderCount())
        .totalRevenue(info.totalRevenue())
        .averageOrderAmount(info.averageOrderAmount())
        .firstOrderDate(info.firstOrderDate())
        .lastOrderDate(info.lastOrderDate())
        .periodStartDate(info.periodStartDate())
        .periodEndDate(info.periodEndDate())
        .periodOrderCount(info.periodOrderCount())
        .periodRevenue(info.periodRevenue())
        .growthRate(info.growthRate())
        .topProducts(
            info.topProducts() != null
                ? info.topProducts().stream().map(this::toResponse).toList()
                : null)
        .build();
  }

  private CustomerSalesSummaryResponse.TopPurchasedProduct toResponse(
      CustomerSalesSummaryInfo.TopPurchasedProduct info) {
    return CustomerSalesSummaryResponse.TopPurchasedProduct.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .orderCount(info.orderCount())
        .purchasedQuantity(info.purchasedQuantity())
        .revenue(info.revenue())
        .revenueRatio(info.revenueRatio())
        .build();
  }
}
