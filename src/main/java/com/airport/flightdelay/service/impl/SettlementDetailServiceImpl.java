package com.airport.flightdelay.service.impl;

import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.airport.flightdelay.mapper.SettlementDetailMapper;
import com.airport.flightdelay.model.entity.SettlementDetail;
import com.airport.flightdelay.service.SettlementDetailService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author ASUS
 * @description 针对表【settlement_detail(结算明细表)】的数据库操作Service实现
 * @createDate 2025-09-17 10:10:40
 */
@Slf4j
@Service
public class SettlementDetailServiceImpl extends ServiceImpl<SettlementDetailMapper, SettlementDetail>
        implements SettlementDetailService {
    /**
     * 根据结算单号获取结算明细列表
     * @param settlementNumber 结算单号
     * @return 结算明细列表
     */
    @Override
    public List<SettlementDetail> getBySettlementNumber(String settlementNumber) {
        if (!StringUtils.hasText(settlementNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单号不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("settlementNumber", settlementNumber)
                .eq("isDelete", 0)
                .orderByAsc("createTime");

        return this.list(queryWrapper);
    }
    /**
     * 根据延误结算单号获取结算明细列表
     * @param delayNumber 延误结算单号
     * @return 结算明细列表
     */
    @Override
    public List<SettlementDetail> getByDelayNumber(String delayNumber) {
        if (!StringUtils.hasText(delayNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "延误结算单号不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("delayNumber", delayNumber)
                .eq("isDelete", 0)
                .orderByAsc("createTime");

        return this.list(queryWrapper);
    }
    /**
     * 根据航班号获取结算明细列表
     * @param flightNumber 航班号
     * @return 结算明细列表
     */
    @Override
    public List<SettlementDetail> getByFlightNumber(String flightNumber) {
        if (!StringUtils.hasText(flightNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班号不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("flightNumber", flightNumber)
                .eq("isDelete", 0)
                .orderByDesc("flightDate");

        return this.list(queryWrapper);
    }
    /**
     * 根据航班日期获取结算明细列表
     * @param flightDate 航班日期
     * @return 结算明细列表
     */
    @Override
    public List<SettlementDetail> getByFlightDate(Date flightDate) {
        if (flightDate == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班日期不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("flightDate", flightDate)
                .eq("isDelete", 0)
                .orderByAsc("flightNumber");

        return this.list(queryWrapper);
    }
    /**
     * 根据收费项目获取结算明细列表
     * @param serviceItem 收费项目
     * @return 结算明细列表
     */
    @Override
    public List<SettlementDetail> getByServiceItem(String serviceItem) {
        if (!StringUtils.hasText(serviceItem)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "收费项目不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("serviceItem", serviceItem)
                .eq("isDelete", 0)
                .orderByDesc("createTime");

        return this.list(queryWrapper);
    }
    /**
     * 根据人员类别获取结算明细列表
     * @param personType 人员类别
     * @return 结算明细列表
     */
    @Override
    public List<SettlementDetail> getByPersonType(String personType) {
        if (!StringUtils.hasText(personType)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "人员类别不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("personType", personType)
                .eq("isDelete", 0)
                .orderByDesc("createTime");

        return this.list(queryWrapper);
    }
    /**
     * 获取结算明细分页列表
     * @param page 分页信息
     * @return 结算明细分页列表
     */
    @Override
    public Page<SettlementDetail> getSettlementDetailPage(Page<SettlementDetail> page) {
        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0)
                .orderByDesc("createTime");

        return this.page(page, queryWrapper);
    }
    /**
     * 批量更新结算明细
     * @param settlementDetails 结算明细列表
     * @return 是否操作成功
     */
    @Override
    public boolean batchUpdateSettlementDetails(List<SettlementDetail> settlementDetails) {
        if (CollectionUtils.isEmpty(settlementDetails)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算明细列表不能为空");
        }

        // 验证数据并重新计算金额
        for (SettlementDetail detail : settlementDetails) {
            validateSettlementDetail(detail);
            recalculateAmounts(detail);
            detail.setUpdateTime(new Date());
        }

        return this.updateBatchById(settlementDetails);
    }
    /**
     * 更新结算明细金额信息
     * @param detailId 结算明细ID
     * @param unitPrice 单价
     * @param quantity 数量
     * @param times 次数
     * @param taxAmount 税费
     * @return 是否操作成功
     */
    @Override
    public boolean updateAmountInfo(Long detailId, BigDecimal unitPrice, Integer quantity, Integer times, BigDecimal taxAmount) {
        SettlementDetail detail = this.getById(detailId);
        if (detail == null || detail.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算明细不存在");
        }

        if (unitPrice != null && unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "单价必须大于等于0");
        }

        if (quantity != null && quantity < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "数量必须大于等于0");
        }

        if (times != null && times < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "次数必须大于等于0");
        }

        if (taxAmount != null && taxAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "税费必须大于等于0");
        }

        // 更新字段
        if (unitPrice != null) detail.setUnitPrice(unitPrice);
        if (quantity != null) detail.setQuantity(quantity);
        if (times != null) detail.setTimes(times);
        if (taxAmount != null) detail.setTaxAmount(taxAmount);

        // 重新计算金额
        recalculateAmounts(detail);
        detail.setUpdateTime(new Date());

        return this.updateById(detail);
    }
    /**
     * 获取结算统计信息
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结算统计信息
     */
    @Override
    public SettlementStatistics getSettlementStatistics(Date startDate, Date endDate) {
        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        if (startDate != null && endDate != null) {
            queryWrapper.between("flightDate", startDate, endDate);
        } else if (startDate != null) {
            queryWrapper.ge("flightDate", startDate);
        } else if (endDate != null) {
            queryWrapper.le("flightDate", endDate);
        }

        List<SettlementDetail> allDetails = this.list(queryWrapper);

        SettlementStatistics statistics = new SettlementStatistics();
        statistics.setTotalDetails(allDetails.size());

        // 按收费项目统计
        Map<String, Long> serviceItemCount = allDetails.stream()
                .collect(Collectors.groupingBy(SettlementDetail::getServiceItem, Collectors.counting()));
        statistics.setServiceItemCount(serviceItemCount);

        // 按人员类别统计
        Map<String, Long> personTypeCount = allDetails.stream()
                .collect(Collectors.groupingBy(SettlementDetail::getPersonType, Collectors.counting()));
        statistics.setPersonTypeCount(personTypeCount);

        // 金额统计
        statistics.setTotalAmountSum(allDetails.stream()
                .map(SettlementDetail::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        statistics.setTotalTaxAmountSum(allDetails.stream()
                .map(SettlementDetail::getTaxAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        statistics.setTotalFinalAmountSum(allDetails.stream()
                .map(SettlementDetail::getFinalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return statistics;
    }
    /**
     * 搜索结算明细列表
     * @param page 分页信息
     * @param settlementNumber 结算编号
     * @param delayNumber 延误编号
     * @param flightNumber 航班编号
     * @param flightDate 航班日期
     * @param serviceItem 收费项目
     * @param personType 人员类别
     * @return 结算明细分页列表
     */
    @Override
    public Page<SettlementDetail> searchSettlementDetails(Page<SettlementDetail> page, String settlementNumber,
                                                          String delayNumber, String flightNumber, Date flightDate,
                                                          String serviceItem, String personType) {
        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        if (StringUtils.hasText(settlementNumber)) {
            queryWrapper.eq("settlementNumber", settlementNumber);
        }
        if (StringUtils.hasText(delayNumber)) {
            queryWrapper.eq("delayNumber", delayNumber);
        }
        if (StringUtils.hasText(flightNumber)) {
            queryWrapper.eq("flightNumber", flightNumber);
        }
        if (flightDate != null) {
            queryWrapper.eq("flightDate", flightDate);
        }
        if (StringUtils.hasText(serviceItem)) {
            queryWrapper.eq("serviceItem", serviceItem);
        }
        if (StringUtils.hasText(personType)) {
            queryWrapper.eq("personType", personType);
        }

        queryWrapper.orderByDesc("createTime");

        return this.page(page, queryWrapper);
    }
    /**
     * 批量创建结算明细
     * @param settlementDetails 结算明细列表
     * @return 是否操作成功
     */
    @Override
    public boolean batchCreateSettlementDetails(List<SettlementDetail> settlementDetails) {
        if (CollectionUtils.isEmpty(settlementDetails)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算明细列表不能为空");
        }

        // 验证数据并计算金额
        for (SettlementDetail detail : settlementDetails) {
            validateSettlementDetail(detail);
            recalculateAmounts(detail);
        }

        // 设置创建时间
        Date now = new Date();
        settlementDetails.forEach(detail -> {
            detail.setCreateTime(now);
            detail.setUpdateTime(now);
            detail.setIsDelete(0);
        });

        return this.saveBatch(settlementDetails);
    }
    /**
     * 获取延误编号对应的金额统计
     * @param delayNumber 延误编号
     * @return 金额统计（包含总金额、总税费、最终金额）
     */
    @Override
    public Map<String, BigDecimal> getAmountSummaryByDelayNumber(String delayNumber) {
        if (!StringUtils.hasText(delayNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "延误结算单号不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("delayNumber", delayNumber)
                .eq("isDelete", 0)
                .select("SUM(totalAmount) as total_amount",
                        "SUM(taxAmount) as total_tax",
                        "SUM(finalAmount) as final_amount");

        Map<String, Object> result = this.getMap(queryWrapper);
        Map<String, BigDecimal> summary = new HashMap<>();

        summary.put("totalAmount", result != null && result.get("totalAmount") != null ?
                new BigDecimal(result.get("totalAmount").toString()) : BigDecimal.ZERO);
        summary.put("totalTax", result != null && result.get("totalTax") != null ?
                new BigDecimal(result.get("totalTax").toString()) : BigDecimal.ZERO);
        summary.put("finalAmount", result != null && result.get("finalAmount") != null ?
                new BigDecimal(result.get("finalAmount").toString()) : BigDecimal.ZERO);

        return summary;
    }
    /**
     * 根据航班号和航班日期获取结算明细列表
     * @param flightNumber 航班号
     * @param flightDate 航班日期
     * @return 结算明细分页列表
     */
    @Override
    public List<SettlementDetail> getByFlightNumberAndDate(String flightNumber, Date flightDate) {
        if (!StringUtils.hasText(flightNumber) || flightDate == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班号和航班日期不能为空");
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("flightNumber", flightNumber)
                .eq("flightDate", flightDate)
                .eq("isDelete", 0)
                .orderByAsc("serviceItem");

        return this.list(queryWrapper);
    }
    /**
     * 计算总金额（单价 * 数量 * 次数）
     * @param unitPrice 单价
     * @param quantity 数量
     * @param times 次数
     * @return 总金额
     */
    @Override
    public BigDecimal calculateTotalAmount(BigDecimal unitPrice, Integer quantity, Integer times) {
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "单价必须大于等于0");
        }

        int qty = quantity != null ? quantity : 1;
        int tms = times != null ? times : 1;

        return unitPrice.multiply(BigDecimal.valueOf(qty))
                .multiply(BigDecimal.valueOf(tms))
                .setScale(2, RoundingMode.HALF_UP);
    }
    /**
     * 计算最终金额（总金额 + 税费）
     * @param totalAmount 总金额
     * @param taxAmount 税费
     * @return 最终金额
     */
    @Override
    public BigDecimal calculateFinalAmount(BigDecimal totalAmount, BigDecimal taxAmount) {
        if (totalAmount == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "总金额不能为空");
        }

        BigDecimal tax = taxAmount != null ? taxAmount : BigDecimal.ZERO;
        return totalAmount.add(tax).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 验证结算明细数据
     * @param detail 结算明细
     *
     */
    private void validateSettlementDetail(SettlementDetail detail) {
        if (!StringUtils.hasText(detail.getSettlementNumber())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单号不能为空");
        }
        if (!StringUtils.hasText(detail.getFlightNumber())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班号不能为空");
        }
        if (detail.getFlightDate() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班日期不能为空");
        }
        if (!StringUtils.hasText(detail.getServiceItem())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "收费项目不能为空");
        }
        if (!StringUtils.hasText(detail.getPersonType())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "人员类别不能为空");
        }
        if (detail.getUnitPrice() == null || detail.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "单价必须大于等于0");
        }
    }

    /**
     * 重新计算金额字段
     * @param detail 结算明细
     */
    private void recalculateAmounts(SettlementDetail detail) {
        // 计算总金额
        BigDecimal totalAmount = calculateTotalAmount(
                detail.getUnitPrice(),
                detail.getQuantity(),
                detail.getTimes()
        );
        detail.setTotalAmount(totalAmount);

        // 计算最终金额
        BigDecimal finalAmount = calculateFinalAmount(totalAmount, detail.getTaxAmount());
        detail.setFinalAmount(finalAmount);
    }

    /**
     * 逻辑删除结算明细
     * @param detailId 结算明细ID
     * @return 是否删除成功
     */
    public boolean logicalDeleteSettlementDetail(Long detailId) {
        SettlementDetail detail = this.getById(detailId);
        if (detail == null || detail.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算明细不存在");
        }

        SettlementDetail updateDetail = new SettlementDetail();
        updateDetail.setSettlement_detailId(detailId);
        updateDetail.setIsDelete(1);
        updateDetail.setUpdateTime(new Date());

        return this.updateById(updateDetail);
    }

    /**
     * 根据延误结算单号批量查询
     * @param delayNumbers 延误结算单号列表
     * @return 延误结算单号到结算明细列表的映射
     */
    public Map<String, List<SettlementDetail>> getDetailsGroupByDelayNumber(List<String> delayNumbers) {
        if (CollectionUtils.isEmpty(delayNumbers)) {
            return new HashMap<>();
        }

        QueryWrapper<SettlementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("delayNumber", delayNumbers)
                .eq("isDelete", 0)
                .orderByAsc("delayNumber")
                .orderByAsc("serviceItem");

        List<SettlementDetail> details = this.list(queryWrapper);
        return details.stream().collect(Collectors.groupingBy(SettlementDetail::getDelayNumber));
    }
}