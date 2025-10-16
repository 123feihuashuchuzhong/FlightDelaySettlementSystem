package com.airport.flightdelay.service;

import com.airport.flightdelay.model.entity.SettlementDetail;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author ASUS
 * @description 针对表【settlement_detail(结算明细表)】的数据库操作Service
 * @createDate 2025-09-17 10:10:40
 */
public interface SettlementDetailService extends IService<SettlementDetail> {

    /**
     * 根据结算单号查询结算明细
     */
    List<SettlementDetail> getBySettlementNumber(String settlementNumber);

    /**
     * 根据延误结算单号查询结算明细
     */
    List<SettlementDetail> getByDelayNumber(String delayNumber);

    /**
     * 根据航班号查询结算明细
     */
    List<SettlementDetail> getByFlightNumber(String flightNumber);

    /**
     * 根据航班日期查询结算明细
     */
    List<SettlementDetail> getByFlightDate(Date flightDate);

    /**
     * 根据收费项目查询结算明细
     */
    List<SettlementDetail> getByServiceItem(String serviceItem);

    /**
     * 根据人员类别查询结算明细
     */
    List<SettlementDetail> getByPersonType(String personType);

    /**
     * 分页查询结算明细
     */
    Page<SettlementDetail> getSettlementDetailPage(Page<SettlementDetail> page);

    /**
     * 批量更新结算明细
     */
    boolean batchUpdateSettlementDetails(List<SettlementDetail> settlementDetails);

    /**
     * 更新金额信息
     */
    boolean updateAmountInfo(Long detailId, BigDecimal unitPrice, Integer quantity, Integer times, BigDecimal taxAmount);

    /**
     * 获取结算统计信息
     */
    SettlementStatistics getSettlementStatistics(Date startDate, Date endDate);

    /**
     * 根据多个条件搜索结算明细
     */
    Page<SettlementDetail> searchSettlementDetails(Page<SettlementDetail> page, String settlementNumber,
                                                   String delayNumber, String flightNumber, Date flightDate,
                                                   String serviceItem, String personType);

    /**
     * 批量创建结算明细
     */
    boolean batchCreateSettlementDetails(List<SettlementDetail> settlementDetails);

    /**
     * 根据延误结算单号获取总金额统计
     */
    Map<String, BigDecimal> getAmountSummaryByDelayNumber(String delayNumber);

    /**
     * 获取某个航班日期的结算明细
     */
    List<SettlementDetail> getByFlightNumberAndDate(String flightNumber, Date flightDate);

    /**
     * 计算总金额（根据单价、数量、次数自动计算）
     */
    BigDecimal calculateTotalAmount(BigDecimal unitPrice, Integer quantity, Integer times);

    /**
     * 计算最终金额（总金额 + 税费）
     */
    BigDecimal calculateFinalAmount(BigDecimal totalAmount, BigDecimal taxAmount);

    // 内部统计类
    class SettlementStatistics {
        private long totalDetails;
        private Map<String, Long> serviceItemCount;
        private Map<String, Long> personTypeCount;
        private BigDecimal totalAmountSum;
        private BigDecimal totalTaxAmountSum;
        private BigDecimal totalFinalAmountSum;

        // getter和setter方法
        public long getTotalDetails() {
            return totalDetails;
        }

        public void setTotalDetails(long totalDetails) {
            this.totalDetails = totalDetails;
        }

        public Map<String, Long> getServiceItemCount() {
            return serviceItemCount;
        }

        public void setServiceItemCount(Map<String, Long> serviceItemCount) {
            this.serviceItemCount = serviceItemCount;
        }

        public Map<String, Long> getPersonTypeCount() {
            return personTypeCount;
        }

        public void setPersonTypeCount(Map<String, Long> personTypeCount) {
            this.personTypeCount = personTypeCount;
        }

        public BigDecimal getTotalAmountSum() {
            return totalAmountSum;
        }

        public void setTotalAmountSum(BigDecimal totalAmountSum) {
            this.totalAmountSum = totalAmountSum;
        }

        public BigDecimal getTotalTaxAmountSum() {
            return totalTaxAmountSum;
        }

        public void setTotalTaxAmountSum(BigDecimal totalTaxAmountSum) {
            this.totalTaxAmountSum = totalTaxAmountSum;
        }

        public BigDecimal getTotalFinalAmountSum() {
            return totalFinalAmountSum;
        }

        public void setTotalFinalAmountSum(BigDecimal totalFinalAmountSum) {
            this.totalFinalAmountSum = totalFinalAmountSum;
        }
    }
}