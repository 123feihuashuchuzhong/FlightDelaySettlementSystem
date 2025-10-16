package com.airport.flightdelay.controller;

import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.model.entity.SettlementDetail;
import com.airport.flightdelay.service.SettlementDetailService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/settlement-detail")
@Slf4j
@Api(tags = "结算详情管理接口")
// 整个Controller生效
@CrossOrigin(origins = "*", maxAge = 3600)
public class SettlementDetailController {

    @Resource
    private SettlementDetailService settlementDetailService;

    @GetMapping("/settlement/{settlementNumber}")
    @ApiOperation(value = "根据结算单号查询结算详情", notes = "根据给定的结算单号查询所有相关的结算详情")
    @ApiImplicitParam(name = "settlementNumber", value = "结算单号", required = true, paramType = "path", dataType = "string")
    public BaseResponse<List<SettlementDetail>> getBySettlementNumber(@PathVariable String settlementNumber) {
        List<SettlementDetail> details = settlementDetailService.getBySettlementNumber(settlementNumber);
        return ResultUtils.success(details);
    }

    @GetMapping("/delay/{delayNumber}")
    @ApiOperation(value = "根据延误单号查询结算详情", notes = "根据给定的延误单号查询所有相关的结算详情")
    @ApiImplicitParam(name = "delayNumber", value = "延误单号", required = true, paramType = "path", dataType = "string")
    public BaseResponse<List<SettlementDetail>> getByDelayNumber(@PathVariable String delayNumber) {
        List<SettlementDetail> details = settlementDetailService.getByDelayNumber(delayNumber);
        return ResultUtils.success(details);
    }

    @GetMapping("/flight/{flightNumber}")
    @ApiOperation(value = "根据航班号查询结算详情", notes = "根据给定的航班号查询所有相关的结算详情")
    @ApiImplicitParam(name = "flightNumber", value = "航班号", required = true, paramType = "path", dataType = "string")
    public BaseResponse<List<SettlementDetail>> getByFlightNumber(@PathVariable String flightNumber) {
        List<SettlementDetail> details = settlementDetailService.getByFlightNumber(flightNumber);
        return ResultUtils.success(details);
    }

    @GetMapping("/flight-date")
    @ApiOperation(value = "根据航班日期查询结算详情", notes = "根据给定的航班日期查询所有相关的结算详情")
    @ApiImplicitParam(name = "flightDate", value = "航班日期", required = true, paramType = "query", dataType = "string", example = "2023-12-31")
    public BaseResponse<List<SettlementDetail>> getByFlightDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date flightDate) {
        List<SettlementDetail> details = settlementDetailService.getByFlightDate(flightDate);
        return ResultUtils.success(details);
    }

    @GetMapping("/page")
    @ApiOperation(value = "分页查询结算详情", notes = "根据分页参数查询所有结算详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页码", required = false, paramType = "query", dataType = "long", defaultValue = "1"),
            @ApiImplicitParam(name = "size", value = "每页数量", required = false, paramType = "query", dataType = "long", defaultValue = "10")
    })
    public BaseResponse<Page<SettlementDetail>> getSettlementDetailPage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<SettlementDetail> page = new Page<>(current, size);
        Page<SettlementDetail> result = settlementDetailService.getSettlementDetailPage(page);
        return ResultUtils.success(result);
    }

    @GetMapping("/statistics")
    @ApiOperation(value = "查询结算详情统计", notes = "根据时间范围查询所有结算详情的统计信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startDate", value = "开始日期", required = false, paramType = "query", dataType = "string", example = "2023-01-01"),
            @ApiImplicitParam(name = "endDate", value = "结束日期", required = false, paramType = "query", dataType = "string", example = "2023-12-31")
    })
    public BaseResponse<SettlementDetailService.SettlementStatistics> getSettlementStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        SettlementDetailService.SettlementStatistics statistics =
                settlementDetailService.getSettlementStatistics(startDate, endDate);
        return ResultUtils.success(statistics);
    }

    @PutMapping("/amount/{detailId}")
    @ApiOperation(value = "更新结算详情金额信息", notes = "根据给定的结算详情ID更新相关的金额信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "detailId", value = "结算详情ID", required = true, paramType = "path", dataType = "long"),
            @ApiImplicitParam(name = "unitPrice", value = "单价", required = false, paramType = "query", dataType = "decimal"),
            @ApiImplicitParam(name = "quantity", value = "数量", required = false, paramType = "query", dataType = "integer"),
            @ApiImplicitParam(name = "times", value = "次数", required = false, paramType = "query", dataType = "integer"),
            @ApiImplicitParam(name = "taxAmount", value = "税额", required = false, paramType = "query", dataType = "decimal")
    })
    public BaseResponse<Boolean> updateAmountInfo(
            @PathVariable Long detailId,
            @RequestParam(required = false) BigDecimal unitPrice,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false) Integer times,
            @RequestParam(required = false) BigDecimal taxAmount) {
        boolean result = settlementDetailService.updateAmountInfo(detailId, unitPrice, quantity, times, taxAmount);
        return ResultUtils.success(result);
    }

    @GetMapping("/search")
    @ApiOperation(value = "搜索结算详情", notes = "根据分页参数和查询条件搜索所有结算详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页码", required = false, paramType = "query", dataType = "long", defaultValue = "1"),
            @ApiImplicitParam(name = "size", value = "每页数量", required = false, paramType = "query", dataType = "long", defaultValue = "10"),
            @ApiImplicitParam(name = "settlementNumber", value = "结算编号", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "delayNumber", value = "延误编号", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "flightNumber", value = "航班号", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "flightDate", value = "航班日期", required = false, paramType = "query", dataType = "string", example = "2023-12-31"),
            @ApiImplicitParam(name = "serviceItem", value = "服务项目", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "personType", value = "人员类型", required = false, paramType = "query", dataType = "string")
    })
    public BaseResponse<Page<SettlementDetail>> searchSettlementDetails(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String settlementNumber,
            @RequestParam(required = false) String delayNumber,
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date flightDate,
            @RequestParam(required = false) String serviceItem,
            @RequestParam(required = false) String personType) {
        Page<SettlementDetail> page = new Page<>(current, size);
        Page<SettlementDetail> result = settlementDetailService.searchSettlementDetails(
                page, settlementNumber, delayNumber, flightNumber, flightDate, serviceItem, personType);
        return ResultUtils.success(result);
    }

    @PostMapping("/batch")
    @ApiOperation(value = "批量创建结算详情", notes = "根据给定的结算详情列表批量创建结算详情")
    @ApiImplicitParam(name = "settlementDetails", value = "结算详情列表", required = true, paramType = "body", dataType = "List<SettlementDetail>")
    public BaseResponse<Boolean> batchCreateSettlementDetails(@RequestBody List<SettlementDetail> settlementDetails) {
        boolean result = settlementDetailService.batchCreateSettlementDetails(settlementDetails);
        return ResultUtils.success(result);
    }

    @GetMapping("/delay-summary/{delayNumber}")
    @ApiOperation(value = "根据延误编号获取结算详情金额摘要", notes = "根据给定的延误编号获取所有相关结算详情的金额摘要")
    @ApiImplicitParam(name = "delayNumber", value = "延误编号", required = true, paramType = "path", dataType = "string")
    public BaseResponse<Map<String, BigDecimal>> getAmountSummaryByDelayNumber(@PathVariable String delayNumber) {
        Map<String, BigDecimal> summary = settlementDetailService.getAmountSummaryByDelayNumber(delayNumber);
        return ResultUtils.success(summary);
    }

    @GetMapping("/flight-details")
    @ApiOperation(value = "根据航班号和日期获取结算详情", notes = "根据给定的航班号和日期获取所有相关的结算详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "flightNumber", value = "航班号", required = true, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "flightDate", value = "航班日期", required = true, paramType = "query", dataType = "string", example = "2023-12-31")
    })
    public BaseResponse<List<SettlementDetail>> getByFlightNumberAndDate(
            @RequestParam String flightNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date flightDate) {
        List<SettlementDetail> details = settlementDetailService.getByFlightNumberAndDate(flightNumber, flightDate);
        return ResultUtils.success(details);
    }

    @PostMapping("/calculate/total")
    @ApiOperation(value = "计算总金额", notes = "根据单价、数量和次数计算总金额")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "unitPrice", value = "单价", required = true, paramType = "query", dataType = "bigdecimal"),
            @ApiImplicitParam(name = "quantity", value = "数量", required = false, paramType = "query", dataType = "integer"),
            @ApiImplicitParam(name = "times", value = "次数", required = false, paramType = "query", dataType = "integer")
    })
    @ApiResponse(code = 200, message = "成功", response = BigDecimal.class)
    public BaseResponse<BigDecimal> calculateTotalAmount(
            @RequestParam BigDecimal unitPrice,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false) Integer times) {
        BigDecimal totalAmount = settlementDetailService.calculateTotalAmount(unitPrice, quantity, times);
        return ResultUtils.success(totalAmount);
    }

    @PostMapping("/calculate/final")
    @ApiOperation(value = "计算最终金额", notes = "根据总金额和税金计算最终金额")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "totalAmount", value = "总金额", required = true, paramType = "query", dataType = "bigdecimal"),
            @ApiImplicitParam(name = "taxAmount", value = "税金", required = false, paramType = "query", dataType = "bigdecimal")
    })
    @ApiResponse(code = 200, message = "成功", response = BigDecimal.class)
    public BaseResponse<BigDecimal> calculateFinalAmount(
            @RequestParam BigDecimal totalAmount,
            @RequestParam(required = false) BigDecimal taxAmount) {
        BigDecimal finalAmount = settlementDetailService.calculateFinalAmount(totalAmount, taxAmount);
        return ResultUtils.success(finalAmount);
    }
}