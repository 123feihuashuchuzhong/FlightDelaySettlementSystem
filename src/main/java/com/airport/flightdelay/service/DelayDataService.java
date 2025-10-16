package com.airport.flightdelay.service;

import com.airport.flightdelay.model.dto.DelayData.DelayDataAddRequest;
import com.airport.flightdelay.model.dto.DelayData.DelayDataReviewRequest;
import com.airport.flightdelay.model.dto.DelayData.DelayDataSettleRequest;
import com.airport.flightdelay.model.dto.DelayData.DelayDataUpdateRequest;
import com.airport.flightdelay.model.dto.DelayData.*;
import com.airport.flightdelay.model.entity.DelayData;
import com.airport.flightdelay.model.vo.DelayDataVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DelayDataService extends IService<DelayData> {

    /**
     * 新增延误数据
     */
    Long addDelayData(DelayDataAddRequest addRequest, HttpServletRequest request);

    /**
     * 更新延误数据
     */
    boolean updateDelayData(DelayDataUpdateRequest updateRequest, HttpServletRequest request);

    /**
     * 审核延误数据
     */
    boolean reviewDelayData(DelayDataReviewRequest reviewRequest, HttpServletRequest request);

    /**
     * 结算延误数据
     */
    boolean settleDelayData(DelayDataSettleRequest settleRequest, HttpServletRequest request);

    /**
     * 分页查询延误数据
     */
    Page<DelayDataVO> queryDelayDataPage(DelayDataQueryRequest queryRequest);

    /**
     * 导出延误数据
     */
    List<DelayDataVO> exportDelayData(DelayDataQueryRequest queryRequest);

    /**
     * 根据ID获取延误数据详情
     */
    DelayDataVO getDelayDataById(Long id);

    /**
     * 删除延误数据
     */
    boolean deleteDelayData(Long id, HttpServletRequest request);

    /**
     * 获取统计信息
     */
    Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * 生成延误编号
     */
    String generateDelayNumber();

    /**
     * 批量结算
     */
    boolean batchSettle(List<Long> ids, HttpServletRequest request);

    /**
     * 批量审核
     */
    boolean batchReview(List<Long> ids, String action, String reviewComments, HttpServletRequest request);

    // === 添加缺失的方法 ===

    /**
     * 查询延误数据（用于分页查询的参数处理）
     */
    Page<DelayDataVO> queryDelayDataPage(DelayDataQueryRequest queryRequest, HttpServletRequest request);

    /**
     * 导出延误数据（带请求参数）
     */
    List<DelayDataVO> exportDelayData(DelayDataQueryRequest queryRequest, HttpServletRequest request);
}