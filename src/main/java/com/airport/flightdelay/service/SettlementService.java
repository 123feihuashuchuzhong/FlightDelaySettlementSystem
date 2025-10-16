package com.airport.flightdelay.service;

import com.airport.flightdelay.model.entity.Settlement;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
* @author ASUS
* @description 针对表【settlement(结算记录表)】的数据库操作Service
* @createDate 2025-09-17 10:10:23
*/
public interface SettlementService extends IService<Settlement> {

    /**
     * 根据结算单号查询
     */
    Settlement getBySettlementNumber(String settlementNumber);

    /**
     * 根据航空公司查询结算记录
     */
    List<Settlement> getByAirline(String airline);

    /**
     * 根据状态查询结算记录
     */
    List<Settlement> getByStatus(String status);

    /**
     * 根据日期范围查询结算记录
     */
    List<Settlement> getByDateRange(Date startDate, Date endDate);

    /**
     * 分页查询结算记录
     */
    Page<Settlement> getSettlementPage(Page<Settlement> page);

    /**
     * 创建结算单
     */
    Settlement createSettlement(Settlement settlement);

    /**
     * 完成结算
     */
    boolean completeSettlement(Long settlementId, String completedBy);

    /**
     * 批量完成结算
     */
    public boolean batchCompleteSettlement(List<Long> settlementIds, String completedBy);

    /**
     * 更新结算金额
     */
    boolean updateAmount(Long settlementId, BigDecimal totalAmount, BigDecimal taxAmount, BigDecimal finalAmount);

    /**
     * 获取结算统计信息
     */
    SettlementStatistics getSettlementStatistics(Date startDate, Date endDate);

    /**
     * 搜索结算记录
     */
    Page<Settlement> searchSettlements(Page<Settlement> page, String settlementNumber, 
                                      String airline, String status, Date startDate, Date endDate);

    /**
     * 根据结算日期查询
     */
    List<Settlement> getBySettlementDate(Date settlementDate);

    /**
     * 获取待结算的记录
     */
    List<Settlement> getPendingSettlements();

    /**
     * 验证结算单号是否唯一
     */
    boolean isSettlementNumberUnique(String settlementNumber, Long excludeId);

    /**
     * 重新计算结算金额
     */
    boolean recalculateAmount(Long settlementId);

    SettlementStatistics getStatisticsByAirline(String airline, Date startDate, Date endDate);
    /**
     * 生成结算单号
     */
    String generateSettlementNumber();

    // 结算统计类
    class SettlementStatistics {
        private long totalCount;
        private long pendingCount;
        private long completedCount;
        private BigDecimal totalAmount;
        private BigDecimal totalTaxAmount;
        private BigDecimal totalFinalAmount;

        // getter和setter方法
        public long getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(long totalCount) {
            this.totalCount = totalCount;
        }

        public long getPendingCount() {
            return pendingCount;
        }

        public void setPendingCount(long pendingCount) {
            this.pendingCount = pendingCount;
        }

        public long getCompletedCount() {
            return completedCount;
        }

        public void setCompletedCount(long completedCount) {
            this.completedCount = completedCount;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }

        public BigDecimal getTotalTaxAmount() {
            return totalTaxAmount;
        }

        public void setTotalTaxAmount(BigDecimal totalTaxAmount) {
            this.totalTaxAmount = totalTaxAmount;
        }

        public BigDecimal getTotalFinalAmount() {
            return totalFinalAmount;
        }

        public void setTotalFinalAmount(BigDecimal totalFinalAmount) {
            this.totalFinalAmount = totalFinalAmount;
        }
    }
}