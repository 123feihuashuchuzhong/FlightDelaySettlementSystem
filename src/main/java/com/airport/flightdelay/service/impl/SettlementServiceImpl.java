package com.airport.flightdelay.service.impl;

import com.airport.flightdelay.constant.SettlementConstant;
import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.airport.flightdelay.mapper.SettlementMapper;
import com.airport.flightdelay.model.entity.Settlement;
import com.airport.flightdelay.service.SettlementService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ASUS
 * @description 针对表【settlement(结算记录表)】的数据库操作Service实现
 * @createDate 2025-09-17 10:10:23
 */
@Slf4j
@Service
public class SettlementServiceImpl extends ServiceImpl<SettlementMapper, Settlement>
        implements SettlementService {
    /**
     * 根据结算单号获取结算记录
     * @param settlementNumber 结算单号
     * @return 结算记录
     */
    @Override
    public Settlement getBySettlementNumber(String settlementNumber) {
        if (!StringUtils.hasText(settlementNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单号不能为空");
        }

        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("settlementNumber", settlementNumber)
                   .eq("isDelete", SettlementConstant.NOT_DELETED);
        
        return this.getOne(queryWrapper);
    }
    /**
     * 根据航空公司获取结算记录列表
     * @param airline 航空公司
     * @return 结算记录列表
     */
    @Override
    public List<Settlement> getByAirline(String airline) {
        if (!StringUtils.hasText(airline)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司不能为空");
        }

        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("airline", airline)
                   .eq("isDelete", SettlementConstant.NOT_DELETED)
                   .orderByDesc("settlementDate");
        
        return this.list(queryWrapper);
    }
    /**
     * 根据状态获取结算记录列表
     * @param status 状态
     * @return 结算记录列表
     */
    @Override
    public List<Settlement> getByStatus(String status) {
        if (!StringUtils.hasText(status)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态不能为空");
        }

        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", status)
                   .eq("isDelete", SettlementConstant.NOT_DELETED)
                   .orderByDesc("settlementDate");
        
        return this.list(queryWrapper);
    }
    /**
     * 根据日期范围获取结算记录列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结算记录列表
     */
    @Override
    public List<Settlement> getByDateRange(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "日期范围不能为空");
        }

        if (startDate.after(endDate)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "开始日期不能晚于结束日期");
        }

        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("settlementDate", startDate, endDate)
                   .eq("isDelete", SettlementConstant.NOT_DELETED)
                   .orderByDesc("settlementDate");
        
        return this.list(queryWrapper);
    }
    /**
     * 获取结算记录分页列表
     * @param page 分页参数
     * @return 结算记录分页列表
     */
    @Override
    public Page<Settlement> getSettlementPage(Page<Settlement> page) {
        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", SettlementConstant.NOT_DELETED)
                   .orderByDesc("settlementDate");
        
        return this.page(page, queryWrapper);
    }
    /**
     * 创建结算记录
     * @param settlement 结算记录
     * @return 结算记录
     */
    @Override
    public Settlement createSettlement(Settlement settlement) {
        // 验证必填字段
        if (settlement == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算信息不能为空");
        }
        if (!StringUtils.hasText(settlement.getSettlementNumber())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单号不能为空");
        }
        if (!StringUtils.hasText(settlement.getAirline())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司不能为空");
        }
        if (settlement.getSettlementDate() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算日期不能为空");
        }

        // 验证结算单号唯一性
        if (!isSettlementNumberUnique(settlement.getSettlementNumber(), null)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单号已存在");
        }

        // 设置默认值
        if (!StringUtils.hasText(settlement.getStatus())) {
            settlement.setStatus(SettlementConstant.STATUS_PENDING);
        }
        if (settlement.getTotalAmount() == null) {
            settlement.setTotalAmount(BigDecimal.ZERO);
        }
        if (settlement.getTaxAmount() == null) {
            settlement.setTaxAmount(BigDecimal.ZERO);
        }
        if (settlement.getFinalAmount() == null) {
            settlement.setFinalAmount(BigDecimal.ZERO);
        }
        
        settlement.setCreateTime(new Date());
        settlement.setUpdateTime(new Date());
        settlement.setIsDelete(SettlementConstant.NOT_DELETED);

        // 计算最终金额
        calculateFinalAmount(settlement);

        this.save(settlement);
        log.info("创建结算单成功，结算单号：{}", settlement.getSettlementNumber());
        return settlement;
    }
    /**
     * 完成结算记录
     * @param settlementId 结算记录ID
     * @param completedBy 完成人
     * @return 是否操作成功
     */
    @Override
    public boolean completeSettlement(Long settlementId, String completedBy) {
        Settlement settlement = this.getById(settlementId);
        if (settlement == null || settlement.getIsDelete() == SettlementConstant.DELETED) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算记录不存在");
        }

        if (SettlementConstant.STATUS_COMPLETED.equals(settlement.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "结算单已完成，不能重复完成");
        }

        settlement.setStatus(SettlementConstant.STATUS_COMPLETED);
        settlement.setCompletedBy(completedBy);
        settlement.setCompleteTime(new Date());
        settlement.setUpdateTime(new Date());

        return this.updateById(settlement);
    }
    /**
     * 批量完成结算记录
     * @param settlementIds 结算记录ID列表
     * @param completedBy 完成人
     * @return 是否操作成功
     */

//       @Override
//    public boolean batchCompleteSettlement(List<Long> settlementIds, String completedBy) {
//        if (CollectionUtils.isEmpty(settlementIds)) {
//            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算ID列表不能为空");
//        }
//
//        List<Settlement> updateList = settlementIds.stream().map(settlementId -> {
//            Settlement settlement = new Settlement();
//            settlement.setId(settlementId);
//            settlement.setStatus(SettlementConstant.STATUS_COMPLETED);
//            settlement.setCompletedBy(completedBy);
//            settlement.setCompleteTime(new Date());
//            settlement.setUpdateTime(new Date());
//            return settlement;
//        }).collect(java.util.stream.Collectors.toList());
//
//        return this.updateBatchById(updateList);
//    }
    @Override
    public boolean batchCompleteSettlement(List<Long> settlementIds, String completedBy) {
        if (CollectionUtils.isEmpty(settlementIds)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算ID列表不能为空");
        }

        // 需要先验证所有结算单是否存在且未删除
        List<Settlement> existingSettlements = this.listByIds(settlementIds);
        if (existingSettlements.size() != settlementIds.size()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "部分结算记录不存在");
        }

        // 检查是否所有结算单都是待处理状态
        boolean allPending = existingSettlements.stream()
                .allMatch(s -> SettlementConstant.STATUS_PENDING.equals(s.getStatus()));
        if (!allPending) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "只能批量完成待处理的结算单");
        }

        List<Settlement> updateList = settlementIds.stream().map(settlementId -> {
            Settlement settlement = new Settlement();
            settlement.setSettlementId(settlementId);
            settlement.setStatus(SettlementConstant.STATUS_COMPLETED);
            settlement.setCompletedBy(completedBy);
            settlement.setCompleteTime(new Date());
            settlement.setUpdateTime(new Date());
            return settlement;
        }).collect(Collectors.toList());

        return this.updateBatchById(updateList);
    }
    /**
     * 更新结算记录金额
     * @param settlementId 结算记录ID
     * @param totalAmount 总金额
     * @param taxAmount 税费总额
     * @param finalAmount 最终金额
     * @return 是否操作成功
     */
    @Override
    public boolean updateAmount(Long settlementId, BigDecimal totalAmount, BigDecimal taxAmount, BigDecimal finalAmount) {
        Settlement settlement = this.getById(settlementId);
        if (settlement == null || settlement.getIsDelete() == SettlementConstant.DELETED) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算记录不存在");
        }

        if (SettlementConstant.STATUS_COMPLETED.equals(settlement.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "已完成的结算单不能修改金额");
        }

        if (totalAmount != null) {
            settlement.setTotalAmount(totalAmount);
        }
        if (taxAmount != null) {
            settlement.setTaxAmount(taxAmount);
        }
        if (finalAmount != null) {
            settlement.setFinalAmount(finalAmount);
        } else {
            // 重新计算最终金额
            calculateFinalAmount(settlement);
        }

        settlement.setUpdateTime(new Date());

        return this.updateById(settlement);
    }
    /**
     * 获取结算记录统计信息
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结算记录统计信息
     */
    @Override
    public SettlementStatistics getSettlementStatistics(Date startDate, Date endDate) {
        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", SettlementConstant.NOT_DELETED);
        
        if (startDate != null && endDate != null) {
            queryWrapper.between("settlementDate", startDate, endDate);
        }

        List<Settlement> settlements = this.list(queryWrapper);

        SettlementStatistics statistics = new SettlementStatistics();
        statistics.setTotalCount(settlements.size());
        statistics.setPendingCount(settlements.stream()
                .filter(s -> SettlementConstant.STATUS_PENDING.equals(s.getStatus()))
                .count());
        statistics.setCompletedCount(settlements.stream()
                .filter(s -> SettlementConstant.STATUS_COMPLETED.equals(s.getStatus()))
                .count());

        // 计算金额总和
        BigDecimal totalAmount = settlements.stream()
                .map(Settlement::getTotalAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalTaxAmount = settlements.stream()
                .map(Settlement::getTaxAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalFinalAmount = settlements.stream()
                .map(Settlement::getFinalAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        statistics.setTotalAmount(totalAmount);
        statistics.setTotalTaxAmount(totalTaxAmount);
        statistics.setTotalFinalAmount(totalFinalAmount);

        return statistics;
    }
    /**
     * 搜索结算记录
     * @param page 分页参数
     * @param settlementNumber 结算单号
     * @param airline 航空公司
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结算记录分页列表
     */
//    @Override
//    public Page<Settlement> searchSettlements(Page<Settlement> page, String settlementNumber,
//                                            String airline, String status, Date startDate, Date endDate) {
//        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("isDelete", SettlementConstant.NOT_DELETED);
//
//        if (StringUtils.hasText(settlementNumber)) {
//            queryWrapper.like("settlementNumber", settlementNumber);
//        }
//        if (StringUtils.hasText(airline)) {
//            queryWrapper.eq("airline", airline);
//        }
//        if (StringUtils.hasText(status)) {
//            queryWrapper.eq("status", status);
//        }
//        if (startDate != null && endDate != null) {
//            queryWrapper.between("settlementDate", startDate, endDate);
//        }
//
//        queryWrapper.orderByDesc("settlementDate");
//
//        return this.page(page, queryWrapper);
//    }
    /**
     * 搜索结算记录
     * @param page 分页参数
     * @param settlementNumber 结算单号
     * @param airline 航空公司
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结算记录分页列表
     */
    @Override
    public Page<Settlement> searchSettlements(Page<Settlement> page, String settlementNumber,
                                              String airline, String status, Date startDate, Date endDate) {
        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", SettlementConstant.NOT_DELETED);

        if (StringUtils.hasText(settlementNumber)) {
            queryWrapper.like("settlementNumber", settlementNumber);
        }
        if (StringUtils.hasText(airline)) {
            queryWrapper.eq("airline", airline);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }

        // 改进日期范围处理
        if (startDate != null || endDate != null) {
            if (startDate != null && endDate != null) {
                if (startDate.after(endDate)) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "开始日期不能晚于结束日期");
                }
                queryWrapper.between("settlementDate", startDate, endDate);
            } else if (startDate != null) {
                queryWrapper.ge("settlementDate", startDate);
            } else if (endDate != null) {
                queryWrapper.le("settlementDate", endDate);
            }
        }

        queryWrapper.orderByDesc("settlementDate");

        return this.page(page, queryWrapper);
    }
    /**
     * 根据结算日期获取结算记录列表
     * @param settlementDate 结算日期
     * @return 结算记录列表
     */
    @Override
    public List<Settlement> getBySettlementDate(Date settlementDate) {
        if (settlementDate == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算日期不能为空");
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(settlementDate);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date dayStart = calendar.getTime();
        
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date dayEnd = calendar.getTime();

        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("settlementDate", dayStart, dayEnd)
                   .eq("isDelete", SettlementConstant.NOT_DELETED)
                   .orderByDesc("createTime");
        
        return this.list(queryWrapper);
    }
    /**
     * 获取所有待处理的结算记录
     * @return 待处理的结算记录列表
     */
    @Override
    public List<Settlement> getPendingSettlements() {
        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", SettlementConstant.STATUS_PENDING)
                   .eq("isDelete", SettlementConstant.NOT_DELETED)
                   .orderByAsc("settlementDate");
        
        return this.list(queryWrapper);
    }
    /**
     * 检查结算单号是否唯一
     * @param settlementNumber 结算单号
     * @param excludeId 排除的结算记录ID（可选）
     * @return 是否唯一
     */
    @Override
    public boolean isSettlementNumberUnique(String settlementNumber, Long excludeId) {
        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("settlementNumber", settlementNumber)
                   .eq("isDelete", SettlementConstant.NOT_DELETED);
        
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        
        return this.count(queryWrapper) == 0;
    }
    /**
     * 重新计算结算记录的金额
     * @param settlementId 结算记录ID
     * @return 是否操作成功
     */
    @Override
    public boolean recalculateAmount(Long settlementId) {
        Settlement settlement = this.getById(settlementId);
        if (settlement == null || settlement.getIsDelete() == SettlementConstant.DELETED) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算记录不存在");
        }

        // 这里可以添加从结算明细表重新计算金额的逻辑
        // 目前只是重新计算最终金额
        calculateFinalAmount(settlement);
        settlement.setUpdateTime(new Date());

        return this.updateById(settlement);
    }

    /**
     * 计算最终金额
     * 1. 获取总金额和税额（如果为null则默认为0）
     * 2. 计算最终金额 = 总金额 - 税额
     * 3. 如果最终金额小于0，则设置为0
     * 4. 设置最终金额（保留2位小数，四舍五入）
     * @param settlement 结算对象，包含总金额和税额信息
     */
    private void calculateFinalAmount(Settlement settlement) {
        // 获取总金额，如果为null则使用BigDecimal.ZERO作为默认值
        BigDecimal totalAmount = settlement.getTotalAmount() != null ? settlement.getTotalAmount() : BigDecimal.ZERO;
        // 获取税额，如果为null则使用BigDecimal.ZERO作为默认值
        BigDecimal taxAmount = settlement.getTaxAmount() != null ? settlement.getTaxAmount() : BigDecimal.ZERO;

        // 计算最终金额 = 总金额 - 税额
        BigDecimal finalAmount = totalAmount.subtract(taxAmount);
        // 如果最终金额小于0，则设置为0
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        // 设置最终金额，保留2位小数并使用四舍五入
        settlement.setFinalAmount(finalAmount.setScale(2, RoundingMode.HALF_UP));}

    /**
     * 生成结算单号（可根据实际业务规则调整）
     * @return 结算单号
     */
    public String generateSettlementNumber() {
        Calendar calendar = Calendar.getInstance();
        String timestamp = String.format("%tY%tm%td%tH%tM%tS", 
                calendar, calendar, calendar, calendar, calendar, calendar);
        return "SETTLE" + timestamp;
    }

    /**
     * 获取指定航空公司的结算统计
     * @param airline 航空公司
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结算统计信息
     */
    public SettlementStatistics getStatisticsByAirline(String airline, Date startDate, Date endDate) {
        QueryWrapper<Settlement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("airline", airline)
                   .eq("isDelete", SettlementConstant.NOT_DELETED);

        if (startDate != null && endDate != null) {
            queryWrapper.between("settlementDate", startDate, endDate);
        }

        List<Settlement> settlements = this.list(queryWrapper);
        return getStatisticsFromList(settlements);
    }

    /**
     * 从列表计算统计信息
     * @param settlements 结算记录列表
     * @return 结算统计信息
     */
    private SettlementStatistics getStatisticsFromList(List<Settlement> settlements) {
        SettlementStatistics statistics = new SettlementStatistics();
        statistics.setTotalCount(settlements.size());
        statistics.setPendingCount(settlements.stream()
                .filter(s -> SettlementConstant.STATUS_PENDING.equals(s.getStatus()))
                .count());
        statistics.setCompletedCount(settlements.stream()
                .filter(s -> SettlementConstant.STATUS_COMPLETED.equals(s.getStatus()))
                .count());

        BigDecimal totalAmount = settlements.stream()
                .map(Settlement::getTotalAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalTaxAmount = settlements.stream()
                .map(Settlement::getTaxAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalFinalAmount = settlements.stream()
                .map(Settlement::getFinalAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        statistics.setTotalAmount(totalAmount);
        statistics.setTotalTaxAmount(totalTaxAmount);
        statistics.setTotalFinalAmount(totalFinalAmount);

        return statistics;
    }
}