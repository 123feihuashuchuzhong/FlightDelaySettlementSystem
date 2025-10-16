package com.airport.flightdelay.service.impl;

import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.airport.flightdelay.mapper.DelayDataMapper;
import com.airport.flightdelay.model.dto.DelayData.*;
import com.airport.flightdelay.model.entity.DelayData;
import com.airport.flightdelay.model.entity.User;
import com.airport.flightdelay.model.vo.DelayDataVO;
import com.airport.flightdelay.service.DelayDataService;
import com.airport.flightdelay.service.UserService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

// 延误数据服务实现类
@Slf4j
@Service
public class DelayDataServiceImpl extends ServiceImpl<DelayDataMapper, DelayData> implements DelayDataService {
    @Resource
    private UserService userService;

    /**
     * 新增延误数据
     * @param addRequest 延误数据添加请求，包含延误相关信息
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 延误数据的ID，若添加失败则抛出业务异常
     * @throws BusinessException 若校验数据失败、生成延误编号失败、计算金额失败、保存数据失败，则抛出业务异常
     */
    // 新增延误数据
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long addDelayData(DelayDataAddRequest addRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        // 校验数据
        validateDelayData(addRequest);
        // 生成延误编号
        String delayNumber = generateDelayNumber();
        // 计算金额
        BigDecimal totalAmount = calculateTotalAmount(addRequest);
        BigDecimal taxAmount = calculateTaxAmount(totalAmount, addRequest.getTaxRate());
        BigDecimal finalAmount = totalAmount.add(taxAmount);

        DelayData delayData = new DelayData();
        BeanUtils.copyProperties(addRequest, delayData);

        // 修复：统一使用LocalDate处理（不再需要转换）
        delayData.setFlightDate(addRequest.getFlightDate());
        delayData.setDelayNumber(delayNumber);
        delayData.setTotalAmount(totalAmount);
        delayData.setTaxAmount(taxAmount);
        delayData.setFinalAmount(finalAmount);
        delayData.setStatus("PENDING");
        delayData.setSettlementStatus("UNSETTLED");
        delayData.setCreatedBy(loginUser.getUserAccount());
        delayData.setCreateTime(LocalDateTime.now());
        delayData.setUpdateTime(LocalDateTime.now());

        boolean saved = this.save(delayData);
        if (!saved) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "保存延误数据失败");
        }
        log.info("新增延误数据成功，延误编号：{}，创建人：{}", delayNumber, loginUser.getUserAccount());
        return delayData.getDelay_dataId();
    }

    /**
     * 更新延误数据
     * @param updateRequest 延误数据更新请求，包含延误相关信息
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 如果更新成功则返回true，否则返回false
     * @throws BusinessException 若校验数据失败、数据不存在、状态不是待审核、更新数据失败，则抛出业务异常
     */
    // 更新延误数据
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateDelayData(DelayDataUpdateRequest updateRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        DelayData delayData = this.getById(updateRequest.getId());
        if (delayData == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "延误数据不存在");
        }
        if (!"PENDING".equals(delayData.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "只能修改待审核的数据");
        }

        // 使用BeanUtils简化字段更新
        BeanUtils.copyProperties(updateRequest, delayData);

        // 重新计算金额
        BigDecimal totalAmount = calculateTotalAmount(delayData);
        BigDecimal taxAmount = calculateTaxAmount(totalAmount, delayData.getTaxRate());
        BigDecimal finalAmount = totalAmount.add(taxAmount);
        delayData.setTotalAmount(totalAmount);
        delayData.setTaxAmount(taxAmount);
        delayData.setFinalAmount(finalAmount);
        delayData.setUpdateTime(LocalDateTime.now());

        return this.updateById(delayData);
    }

    /**
     * 审核延误数据
     * @param reviewRequest 延误数据审核请求，包含审核相关信息
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 如果审核成功则返回true，否则返回false
     * @throws BusinessException 若校验数据失败、数据不存在、状态不是待审核、审核数据失败，则抛出业务异常
     */
    // 审核延误数据
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reviewDelayData(DelayDataReviewRequest reviewRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        DelayData delayData = this.getById(reviewRequest.getId());
        if (delayData == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "延误数据不存在");
        }
        if (!"PENDING".equals(delayData.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "只能审核待审核的数据");
        }
        if ("APPROVE".equals(reviewRequest.getAction())) {
            delayData.setStatus("APPROVED");
            delayData.setReviewedBy(loginUser.getUserAccount());
        } else if ("REJECT".equals(reviewRequest.getAction())) {
            delayData.setStatus("REJECTED");
            delayData.setReviewedBy(loginUser.getUserAccount());
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "无效的操作类型");
        }
        delayData.setUpdateTime(LocalDateTime.now());
        return this.updateById(delayData);
    }

    /**
     * 结算延误数据
     * @param settleRequest 延误数据结算请求，包含结算相关信息
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 如果结算成功则返回true，否则返回false
     * @throws BusinessException 若校验数据失败、数据不存在、状态不是已审核、结算数据失败，则抛出业务异常
     */
    // 结算延误数据
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean settleDelayData(DelayDataSettleRequest settleRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        DelayData delayData = this.getById(settleRequest.getId());
        if (delayData == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "延误数据不存在");
        }
        if (!"APPROVED".equals(delayData.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "只能结算已审核的数据");
        }
        if ("SETTLED".equals(delayData.getSettlementStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "数据已结算");
        }
        delayData.setSettlementStatus("SETTLED");
        delayData.setSettlementTime(LocalDateTime.now());
        delayData.setSettledBy(loginUser.getUserAccount());
        delayData.setUpdateTime(LocalDateTime.now());
        return this.updateById(delayData);
    }

    /**
     * 分页查询延误数据
     * @param queryRequest 延误数据查询请求，包含查询条件
     * @return 包含延误数据VO对象的分页结果
     */
    // 查询延误数据分页
    @Override
    public Page<DelayDataVO> queryDelayDataPage(DelayDataQueryRequest queryRequest) {
        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();
        Map<String, Object> params = new HashMap<>();
        params.put("flightNumber", queryRequest.getFlightNumber());
        params.put("delayNumber", queryRequest.getDelayNumber());
        params.put("flightDateStart", queryRequest.getFlightDateStart());
        params.put("flightDateEnd", queryRequest.getFlightDateEnd());
        params.put("airline", queryRequest.getAirline());
        params.put("personType", queryRequest.getPersonType());
        params.put("serviceItem", queryRequest.getServiceItem());
        params.put("department", queryRequest.getDepartment());
        params.put("status", queryRequest.getStatus());
        params.put("settlementStatus", queryRequest.getSettlementStatus());
        params.put("sortField", queryRequest.getSortField());
        params.put("sortOrder", queryRequest.getSortOrder());

        Page<DelayData> delayDataPage = (Page<DelayData>) baseMapper.selectDelayDataPage(new Page<>(current, size), params);
        Page<DelayDataVO> delayDataVOPage = new Page<>(current, size, delayDataPage.getTotal());
        List<DelayDataVO> delayDataVOList = delayDataPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        delayDataVOPage.setRecords(delayDataVOList);
        return delayDataVOPage;
    }

    /**
     * 导出延误数据
     * @param queryRequest 延误数据查询请求，包含查询条件
     * @return 包含延误数据VO对象的列表
     */
    // 导出延误数据
    @Override
    public List<DelayDataVO> exportDelayData(DelayDataQueryRequest queryRequest) {
        Map<String, Object> params = new HashMap<>();
        params.put("flightDateStart", queryRequest.getFlightDateStart());
        params.put("flightDateEnd", queryRequest.getFlightDateEnd());
        params.put("airline", queryRequest.getAirline());
        params.put("status", queryRequest.getStatus());
        params.put("settlementStatus", queryRequest.getSettlementStatus());
        params.put("flightNumber", queryRequest.getFlightNumber());
        params.put("delayNumber", queryRequest.getDelayNumber());
        params.put("personType", queryRequest.getPersonType());
        params.put("serviceItem", queryRequest.getServiceItem());
        params.put("department", queryRequest.getDepartment());

        List<DelayData> delayDataList = baseMapper.selectForExport(params);
        return delayDataList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取延误数据详情
     * @param id 延误数据ID
     * @return 延误数据VO对象
     */
    // 根据ID查询延误数据详情
    @Override
    public DelayDataVO getDelayDataById(Long id) {
        DelayData delayData = this.getById(id);
        if (delayData == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "延误数据不存在");
        }
        return convertToVO(delayData);
    }

    /**
     * 删除延误数据
     * @param id 延误数据ID
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 如果删除成功则返回true，否则返回false
     */
    // 删除延误数据
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteDelayData(Long id, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        DelayData delayData = this.getById(id);
        if (delayData == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "延误数据不存在");
        }

        // 仅管理员或创建人可删除
        if (!"admin".equals(loginUser.getUserRole()) && !loginUser.getUserAccount().equals(delayData.getCreatedBy())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无删除权限");
        }

        // 逻辑删除
        return this.removeById(id);
    }

    /**
     * 获取统计信息
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 包含统计信息的Map对象
     */
    // 统计延误数据
    @Override
    public Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> statisticsMap = new HashMap<>();

        try {
            // 按状态统计数量
            List<Map<String, Object>> statusCountList = baseMapper.countByStatus(startDate, endDate);
            Map<String, Long> statusCountMap = statusCountList.stream()
                    .collect(Collectors.toMap(
                            map -> (String) map.get("status"),
                            map -> (Long) map.get("count"),
                            (k1, k2) -> k2
                    ));
            statisticsMap.put("statusCount", statusCountMap);

            // 按航空公司统计金额
            List<Map<String, Object>> airlineAmountList = baseMapper.sumAmountByAirline(startDate, endDate);
            Map<String, BigDecimal> airlineAmountMap = airlineAmountList.stream()
                    .collect(Collectors.toMap(
                            map -> (String) map.get("airline"),
                            map -> (BigDecimal) map.get("total_amount"),
                            (k1, k2) -> k2
                    ));
            statisticsMap.put("airlineAmount", airlineAmountMap);

            // 结算汇总统计
            List<Map<String, Object>> settlementSummaryList = baseMapper.getSettlementSummary(startDate, endDate);
            statisticsMap.put("settlementSummary", settlementSummaryList);

        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取统计信息失败");
        }

        return statisticsMap;
    }

    /**
     * 生成延误数据编号
     * @return 生成的延误数据编号
     */
    // 生成延误数据编号
    @Override
    public String generateDelayNumber() {
        // 格式：DLY + 年月日（yyyyMMdd） + 6位随机数
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%06d", new Random().nextInt(1000000));
        return "DLY" + dateStr + randomStr;
    }

    /**
     * 批量结算延误数据
     * @param ids 延误数据ID列表
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 如果批量结算成功则返回true，否则返回false
     */
    // 批量结算延误数据
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSettle(List<Long> ids, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        List<DelayData> delayDataList = this.listByIds(ids);
        if (delayDataList.size() != ids.size()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "部分延误数据不存在");
        }
        // 校验所有数据均为已审核且未结算
        boolean invalid = delayDataList.stream()
                .anyMatch(data -> !"APPROVED".equals(data.getStatus()) || "SETTLED".equals(data.getSettlementStatus()));
        if (invalid) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仅支持已审核且未结算的数据批量结算");
        }
        // 批量更新结算状态
        LocalDateTime now = LocalDateTime.now();
        delayDataList.forEach(data -> {
            data.setSettlementStatus("SETTLED");
            data.setSettlementTime(now);
            data.setSettledBy(loginUser.getUserAccount());
            data.setUpdateTime(now);
        });
        return this.updateBatchById(delayDataList);
    }

    /**
     * 批量审核延误数据
     * @param ids 延误数据ID列表
     * @param action 审核操作，"APPROVE"为审核通过，"REJECT"为审核拒绝
     * @param reviewComments 审核备注
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 如果批量审核成功则返回true，否则返回false
     */
    // 批量审核延误数据
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchReview(List<Long> ids, String action, String reviewComments, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        List<DelayData> delayDataList = this.listByIds(ids);
        if (delayDataList.size() != ids.size()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "部分延误数据不存在");
        }
        // 校验所有数据均为待审核
        boolean invalid = delayDataList.stream()
                .anyMatch(data -> !"PENDING".equals(data.getStatus()));
        if (invalid) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仅支持待审核的数据批量审核");
        }
        // 批量更新审核状态
        LocalDateTime now = LocalDateTime.now();
        String status = "APPROVE".equals(action) ? "APPROVED" : "REJECTED";
        delayDataList.forEach(data -> {
            data.setStatus(status);
            data.setReviewedBy(loginUser.getUserAccount());
            data.setUpdateTime(now);
        });
        return this.updateBatchById(delayDataList);
    }

    // === 添加缺失的方法实现 ===

    /**
     * 分页查询延误数据（带请求参数）
     */
    @Override
    public Page<DelayDataVO> queryDelayDataPage(DelayDataQueryRequest queryRequest, HttpServletRequest request) {
        // 可以在这里添加权限校验等逻辑
        return queryDelayDataPage(queryRequest);
    }

    /**
     * 导出延误数据（带请求参数）
     */
    @Override
    public List<DelayDataVO> exportDelayData(DelayDataQueryRequest queryRequest, HttpServletRequest request) {
        // 可以在这里添加权限校验等逻辑
        return exportDelayData(queryRequest);
    }

    /**
     * 校验延误数据新增请求参数
     * @param addRequest 延误数据新增请求对象
     */
    public void validateDelayData(DelayDataAddRequest addRequest) {
        if (StringUtils.isEmpty(addRequest.getFlightNumber())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班号不能为空");
        }
        if (addRequest.getFlightDate() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班日期不能为空");
        }
        if (StringUtils.isEmpty(addRequest.getAirline())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司不能为空");
        }
        if (StringUtils.isEmpty(addRequest.getDelayReason())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "延误原因不能为空");
        }
        if (StringUtils.isEmpty(addRequest.getServiceItem())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "服务项目不能为空");
        }
        if (addRequest.getUnitPrice() == null || addRequest.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "单价必须大于0");
        }
        if (addRequest.getTaxRate() == null || addRequest.getTaxRate().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "税率不能小于0");
        }
        // 按服务项目校验必填字段
        String serviceItem = addRequest.getServiceItem();
        if ("餐饮".equals(serviceItem)) {
            if (addRequest.getPersonCount() == null || addRequest.getPersonCount() <= 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "餐饮服务需填写有效人数");
            }
            if (addRequest.getTimes() == null || addRequest.getTimes() <= 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "餐饮服务需填写有效次数");
            }
        } else if ("住宿".equals(serviceItem)) {
            if (addRequest.getRoomCount() == null || addRequest.getRoomCount() <= 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "住宿服务需填写有效房间数");
            }
        } else if ("交通".equals(serviceItem)) {
            if (addRequest.getPersonCount() == null || addRequest.getPersonCount() <= 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "交通服务需填写有效人数");
            }
        }
    }

    /**
     * 计算总金额（未含税）
     */
    public BigDecimal calculateTotalAmount(DelayDataAddRequest addRequest) {
        BigDecimal unitPrice = addRequest.getUnitPrice();
        Integer count = 0;
        String serviceItem = addRequest.getServiceItem();
        if ("餐饮".equals(serviceItem)) {
            // 餐饮：人数 * 次数
            count = addRequest.getPersonCount() * addRequest.getTimes();
        } else if ("住宿".equals(serviceItem)) {
            // 住宿：房间数（默认按1晚计算，若需多晚可扩展times字段）
            count = addRequest.getRoomCount() * (addRequest.getTimes() == null ? 1 : addRequest.getTimes());
        } else if ("交通".equals(serviceItem)) {
            // 交通：人数
            count = addRequest.getPersonCount();
        }
        return unitPrice.multiply(new BigDecimal(count));
    }

    /**
     * 计算总金额（未含税）- 重载，用于更新操作
     */
    public BigDecimal calculateTotalAmount(DelayData delayData) {
        BigDecimal unitPrice = delayData.getUnitPrice();
        Integer count = 0;
        String serviceItem = delayData.getServiceItem();
        if ("餐饮".equals(serviceItem)) {
            count = delayData.getPersonCount() * delayData.getTimes();
        } else if ("住宿".equals(serviceItem)) {
            count = delayData.getRoomCount() * (delayData.getTimes() == null ? 1 : delayData.getTimes());
        } else if ("交通".equals(serviceItem)) {
            count = delayData.getPersonCount();
        }
        return unitPrice.multiply(new BigDecimal(count));
    }

    /**
     * 计算税额（总金额 * 税率）
     */
    public BigDecimal calculateTaxAmount(BigDecimal totalAmount, BigDecimal taxRate) {
        // 税率转换为小数（如13% → 0.13）
        BigDecimal rate = taxRate.divide(new BigDecimal(100), 4, BigDecimal.ROUND_HALF_UP);
        // 税额保留2位小数
        return totalAmount.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 实体类转换为VO
     */
    public DelayDataVO convertToVO(DelayData delayData) {
        DelayDataVO vo = new DelayDataVO();
        BeanUtils.copyProperties(delayData, vo);

        // 修复：直接使用LocalDate/LocalDateTime，不需要转换
        // 假设实体类已经使用Java 8日期类型
        vo.setFlightDate(delayData.getFlightDate());
        vo.setSettlementTime(delayData.getSettlementTime());
        vo.setCreateTime(delayData.getCreateTime());
        vo.setUpdateTime(delayData.getUpdateTime());

        return vo;
    }
}