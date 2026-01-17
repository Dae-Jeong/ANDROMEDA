package me.daejeong.andromeda.common.service.analytics;

import java.time.LocalDate;
import me.daejeong.andromeda.common.dto.analytics.LeadTimeAnalysisInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseBySupplierInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseSummaryInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 구매 분석 서비스 */
public interface PurchaseAnalyticsService {

  /** 구매 요약 조회 */
  PurchaseSummaryInfo getPurchaseSummary(
      LocalDate startDate, LocalDate endDate, ServiceContext context);

  /** 공급업체별 구매 조회 */
  PurchaseBySupplierInfo getPurchaseBySupplier(
      LocalDate startDate, LocalDate endDate, ServiceContext context);

  /** 리드타임 분석 */
  LeadTimeAnalysisInfo getLeadTimeAnalysis(
      LocalDate startDate, LocalDate endDate, ServiceContext context);
}
