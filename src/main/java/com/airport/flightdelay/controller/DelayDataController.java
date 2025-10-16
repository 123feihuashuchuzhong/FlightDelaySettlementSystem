package com.airport.flightdelay.controller;

import com.airport.flightdelay.annotation.AuthCheck;
import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.model.dto.DelayData.DelayDataAddRequest;
import com.airport.flightdelay.model.dto.DelayData.*;
import com.airport.flightdelay.model.vo.DelayDataVO;
import com.airport.flightdelay.service.DelayDataService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/delay")
@Slf4j
@Api(tags = "延误数据管理接口")
// 整个Controller生效
@CrossOrigin(origins = "*", maxAge = 3600)
public class DelayDataController {

    @Resource
    private DelayDataService delayDataService;
    /**
     * 新增延误数据
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增延误数据", notes = "新增一条延误数据记录")
    @ApiImplicitParam(name = "addRequest", value = "延误数据新增请求参数", required = true, dataType = "DelayDataAddRequest")
    public BaseResponse<Long> addDelayData(@RequestBody DelayDataAddRequest addRequest, HttpServletRequest request) {
        Long id = delayDataService.addDelayData(addRequest, request);
        return ResultUtils.success(id);
    }
    /**
     * 更新延误数据
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新延误数据", notes = "更新一条延误数据记录")
    @ApiImplicitParam(name = "updateRequest", value = "延误数据更新请求参数", required = true, dataType = "DelayDataUpdateRequest")
    public BaseResponse<Boolean> updateDelayData(@RequestBody DelayDataUpdateRequest updateRequest, HttpServletRequest request) {
        boolean result = delayDataService.updateDelayData(updateRequest, request);
        return ResultUtils.success(result);
    }
    /**
     * 审核延误数据
     */
    @PostMapping("/review")
    @AuthCheck(mustRole = "admin")
    @ApiOperation(value = "审核延误数据", notes = "审核一条延误数据记录")
    @ApiImplicitParam(name = "reviewRequest", value = "延误数据审核请求参数", required = true, dataType = "DelayDataReviewRequest")
    public BaseResponse<Boolean> reviewDelayData(@RequestBody DelayDataReviewRequest reviewRequest, HttpServletRequest request) {
        boolean result = delayDataService.reviewDelayData(reviewRequest, request);
        return ResultUtils.success(result);
    }
    /**
     * 结算延误数据
     */
    @PostMapping("/settle")
    @AuthCheck(mustRole = "admin")
    @ApiOperation(value = "结算延误数据", notes = "结算一条延误数据记录")
    @ApiImplicitParam(name = "settleRequest", value = "延误数据结算请求参数", required = true, dataType = "DelayDataSettleRequest")
    public BaseResponse<Boolean> settleDelayData(@RequestBody DelayDataSettleRequest settleRequest, HttpServletRequest request) {
        boolean result = delayDataService.settleDelayData(settleRequest, request);
        return ResultUtils.success(result);
    }
    /**
     * 分页查询延误数据
     */
    @GetMapping("/page")
    @ApiOperation(value = "分页查询延误数据", notes = "根据查询条件分页返回延误数据列表")
    @ApiImplicitParam(name = "queryRequest", value = "延误数据查询请求参数", required = true, dataType = "DelayDataQueryRequest")
    public BaseResponse<Page<DelayDataVO>> queryDelayDataPage(DelayDataQueryRequest queryRequest) {
        Page<DelayDataVO> page = delayDataService.queryDelayDataPage(queryRequest);
        return ResultUtils.success(page);
    }
    /**
     * 导出延误数据
     */
    @GetMapping("/export")
    @ApiOperation(value = "导出延误数据", notes = "根据查询条件导出延误数据列表")
    @ApiImplicitParam(name = "queryRequest", value = "延误数据查询请求参数", required = true, dataType = "DelayDataQueryRequest")
    public BaseResponse<List<DelayDataVO>> exportDelayData(DelayDataQueryRequest queryRequest) {
        List<DelayDataVO> list = delayDataService.exportDelayData(queryRequest);
        return ResultUtils.success(list);
    }
    /**
     * 根据ID查询延误数据
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "根据ID查询延误数据", notes = "根据延误数据ID返回延误数据详情")
    @ApiImplicitParam(name = "id", value = "延误数据ID", required = true, dataType = "Long")
    public BaseResponse<DelayDataVO> getDelayDataById(@PathVariable Long id) {
        DelayDataVO vo = delayDataService.getDelayDataById(id);
        return ResultUtils.success(vo);
    }
    /**
     * 根据ID删除延误数据
     */
    @DeleteMapping("/{id}")
    @AuthCheck(mustRole = "admin")
    @ApiOperation(value = "根据ID删除延误数据", notes = "根据延误数据ID删除延误数据记录")
    @ApiImplicitParam(name = "id", value = "延误数据ID", required = true, dataType = "Long")
    public BaseResponse<Boolean> deleteDelayData(@PathVariable Long id, HttpServletRequest request) {
        boolean result = delayDataService.deleteDelayData(id, request);
        return ResultUtils.success(result);
    }
    /**
     * 获取统计信息
     */
    @GetMapping("/statistics")
    @ApiOperation(value = "获取统计信息", notes = "根据时间范围返回延误数据的统计信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startDate", value = "开始日期", required = true, dataType = "LocalDate"),
            @ApiImplicitParam(name = "endDate", value = "结束日期", required = true, dataType = "LocalDate")
    })
    public BaseResponse<Map<String, Object>> getStatistics(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Map<String, Object> result = delayDataService.getStatistics(startDate, endDate);
        return ResultUtils.success(result);
    }
    /**
     * 批量结算延误数据
     */
    @PostMapping("/batch/settle")
    @AuthCheck(mustRole = "admin")
    @ApiOperation(value = "批量结算延误数据", notes = "批量结算延误数据记录")
    @ApiImplicitParam(name = "ids", value = "延误数据ID列表", required = true, dataType = "List<Long>")
    public BaseResponse<Boolean> batchSettle(@RequestBody List<Long> ids, HttpServletRequest request) {
        boolean result = delayDataService.batchSettle(ids, request);
        return ResultUtils.success(result);
    }
    /**
     * 批量审核延误数据
     */
    @PostMapping("/batch/review")
    @AuthCheck(mustRole = "admin")
    @ApiOperation(value = "批量审核延误数据", notes = "批量审核延误数据记录")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "ids", value = "延误数据ID列表", required = true, dataType = "List<Long>"),
        @ApiImplicitParam(name = "action", value = "审核操作（approve/reject）", required = true, dataType = "String"),
        @ApiImplicitParam(name = "reviewComments", value = "审核评论", required = false, dataType = "String")
    })
    public BaseResponse<Boolean> batchReview(
            @RequestBody List<Long> ids,
            @RequestParam String action,
            @RequestParam(required = false) String reviewComments,
            HttpServletRequest request) {
        boolean result = delayDataService.batchReview(ids, action, reviewComments, request);
        return ResultUtils.success(result);
    }
}