package me.daejeong.andromeda.common.service.analytics.impl;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.analytics.LeadTimeAnalysisInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseBySupplierInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseSummaryInfo;
import me.daejeong.andromeda.common.service.analytics.PurchaseAnalyticsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 구매 분석 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseAnalyticsServiceImpl implements PurchaseAnalyticsService {

  @Override
  public PurchaseSummaryInfo getPurchaseSummary(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public PurchaseBySupplierInfo getPurchaseBySupplier(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public LeadTimeAnalysisInfo getLeadTimeAnalysis(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
