package com.airport.flightdelay.controller;

import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.model.entity.Settlement;
import com.airport.flightdelay.service.SettlementService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 结算单控制器，提供结算单相关的RESTful API
 */
@RestController
@RequestMapping("/settlement")
@Slf4j
@Api(tags = "结算单管理接口")
// 整个Controller生效
@CrossOrigin(origins = "*", maxAge = 3600)
public class SettlementController {

    @Resource
    private SettlementService settlementService;

    /**
     * 创建结算单
     * @param settlement 结算单信息
     * @return 创建成功的结算单
     */
    @PostMapping("/create")
    @ApiOperation(value = "创建结算单", notes = "根据结算单信息创建新的结算单")
    @ApiImplicitParam(name = "settlement", value = "结算单信息", required = true, paramType = "body", dataType = "Settlement")
    public BaseResponse<Settlement> createSettlement(@RequestBody Settlement settlement) {
        Settlement result = settlementService.createSettlement(settlement);
        return ResultUtils.success(result);
    }

    /**
     * 根据结算单号查询结算单
     * @param settlementNumber 结算单号
     * @return 结算单信息
     */
    @GetMapping("/number/{settlementNumber}")
    @ApiOperation(value = "根据结算单号查询结算单", notes = "根据结算单号查询结算单信息")
    @ApiImplicitParam(name = "settlementNumber", value = "结算单号", required = true, paramType = "path", dataType = "String")
    public BaseResponse<Settlement> getBySettlementNumber(@PathVariable String settlementNumber) {
        Settlement settlement = settlementService.getBySettlementNumber(settlementNumber);
        return ResultUtils.success(settlement);
    }

    /**
     * 根据航空公司查询结算单列表
     * @param airline 航空公司代码
     * @return 结算单列表
     */
    @GetMapping("/airline/{airline}")
    @ApiOperation(value = "根据航空公司查询结算单列表", notes = "根据航空公司代码查询该航空公司的所有结算单列表")
    @ApiImplicitParam(name = "airline", value = "航空公司代码", required = true, paramType = "path", dataType = "String")
    public BaseResponse<List<Settlement>> getByAirline(@PathVariable String airline) {
        List<Settlement> settlements = settlementService.getByAirline(airline);
        return ResultUtils.success(settlements);
    }

    /**
     * 根据状态查询结算单列表
     * @param status 结算单状态
     * @return 结算单列表
     */
    @GetMapping("/status/{status}")
    @ApiOperation(value = "根据状态查询结算单列表", notes = "根据结算单状态查询所有符合条件的结算单列表")
    @ApiImplicitParam(name = "status", value = "结算单状态", required = true, paramType = "path", dataType = "String")
    public BaseResponse<List<Settlement>> getByStatus(@PathVariable String status) {
        List<Settlement> settlements = settlementService.getByStatus(status);
        return ResultUtils.success(settlements);
    }

    /**
     * 查询待处理结算单列表
     * @return 待处理结算单列表
     */
    @GetMapping("/pending")
    @ApiOperation(value = "查询待处理结算单列表", notes = "查询所有状态为待处理的结算单列表")
    public BaseResponse<List<Settlement>> getPendingSettlements() {
        List<Settlement> settlements = settlementService.getPendingSettlements();
        return ResultUtils.success(settlements);
    }

    /**
     * 完成结算单
     * @param settlementId 结算单ID
     * @param completedBy 完成人
     * @return 是否成功
     */
    @PutMapping("/complete/{settlementId}")
    @ApiOperation(value = "完成结算单", notes = "根据结算单ID和完成人完成结算单")
    @ApiImplicitParam(name = "settlementId", value = "结算单ID", required = true, paramType = "path", dataType = "Long")
    public BaseResponse<Boolean> completeSettlement(
            @PathVariable Long settlementId,
            @RequestParam String completedBy) {
        boolean result = settlementService.completeSettlement(settlementId, completedBy);
        return ResultUtils.success(result);
    }

    /**
     * 更新结算单金额
     * @param settlementId 结算单ID
     * @param totalAmount 总金额
     * @param taxAmount 税额
     * @param finalAmount 最终金额
     * @return 是否成功
     */
    @PutMapping("/amount/{settlementId}")
    @ApiOperation(value = "更新结算单金额", notes = "根据结算单ID和金额信息更新结算单金额")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "settlementId", value = "结算单ID", required = true, paramType = "path", dataType = "Long"),
        @ApiImplicitParam(name = "totalAmount", value = "总金额", required = false, paramType = "query", dataType = "BigDecimal"),
        @ApiImplicitParam(name = "taxAmount", value = "税额", required = false, paramType = "query", dataType = "BigDecimal"),
        @ApiImplicitParam(name = "finalAmount", value = "最终金额", required = false, paramType = "query", dataType = "BigDecimal")
    })
    public BaseResponse<Boolean> updateAmount(
            @PathVariable Long settlementId,
            @RequestParam(required = false) BigDecimal totalAmount,
            @RequestParam(required = false) BigDecimal taxAmount,
            @RequestParam(required = false) BigDecimal finalAmount) {
        boolean result = settlementService.updateAmount(settlementId, totalAmount, taxAmount, finalAmount);
        return ResultUtils.success(result);
    }

    /**
     * 分页查询结算单
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    @GetMapping("/page")
    @ApiOperation(value = "分页查询结算单", notes = "根据分页参数查询所有结算单列表")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "current", value = "当前页", required = false, paramType = "query", dataType = "long", defaultValue = "1"),
        @ApiImplicitParam(name = "size", value = "每页大小", required = false, paramType = "query", dataType = "long", defaultValue = "10")
    })
    public BaseResponse<Page<Settlement>> getSettlementPage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<Settlement> page = new Page<>(current, size);
        Page<Settlement> result = settlementService.getSettlementPage(page);
        return ResultUtils.success(result);
    }

    /**
     * 获取结算统计信息
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计信息
     */
    @GetMapping("/statistics")
    @ApiOperation(value = "获取结算统计信息", notes = "根据日期范围查询结算单的统计信息")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "startDate", value = "开始日期", required = false, paramType = "query", dataType = "string", format = "yyyy-MM-dd"),
        @ApiImplicitParam(name = "endDate", value = "结束日期", required = false, paramType = "query", dataType = "string", format = "yyyy-MM-dd")
    })
    public BaseResponse<SettlementService.SettlementStatistics> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        SettlementService.SettlementStatistics statistics = settlementService.getSettlementStatistics(startDate, endDate);
        return ResultUtils.success(statistics);
    }

    /**
     * 搜索结算单
     * @param current 当前页
     * @param size 每页大小
     * @param settlementNumber 结算单号
     * @param airline 航空公司
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    @GetMapping("/search")
    @ApiOperation(value = "搜索结算单", notes = "根据分页参数和查询条件搜索结算单列表")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "current", value = "当前页", required = false, paramType = "query", dataType = "long", defaultValue = "1"),
        @ApiImplicitParam(name = "size", value = "每页大小", required = false, paramType = "query", dataType = "long", defaultValue = "10"),
        @ApiImplicitParam(name = "settlementNumber", value = "结算单号", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "airline", value = "航空公司", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "status", value = "状态", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "startDate", value = "开始日期", required = false, paramType = "query", dataType = "string", format = "yyyy-MM-dd"),
        @ApiImplicitParam(name = "endDate", value = "结束日期", required = false, paramType = "query", dataType = "string", format = "yyyy-MM-dd")
    })
    public BaseResponse<Page<Settlement>> searchSettlements(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String settlementNumber,
            @RequestParam(required = false) String airline,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        Page<Settlement> page = new Page<>(current, size);
        Page<Settlement> result = settlementService.searchSettlements(page, settlementNumber,
                airline, status, startDate, endDate);
        return ResultUtils.success(result);
    }

    /**
     * 生成结算单号
     * @return 生成的结算单号
     */
    @GetMapping("/generate-number")
    @ApiOperation(value = "生成结算单号", notes = "根据当前时间生成唯一的结算单号")
    public BaseResponse<String> generateSettlementNumber() {
        String settlementNumber = settlementService.generateSettlementNumber();
        return ResultUtils.success(settlementNumber);
    }

    /**
     * 重新计算结算单金额
     * @param settlementId 结算单ID
     * @return 是否成功
     */
    @PutMapping("/recalculate/{settlementId}")
    @ApiOperation(value = "重新计算结算单金额", notes = "根据结算单ID重新计算金额")
    @ApiImplicitParam(name = "settlementId", value = "结算单ID", required = true, paramType = "path", dataType = "long")
    public BaseResponse<Boolean> recalculateAmount(@PathVariable Long settlementId) {
        boolean result = settlementService.recalculateAmount(settlementId);
        return ResultUtils.success(result);
    }

    /**
     * 批量完成结算单
     * @param settlementIds 结算单ID列表
     * @param completedBy 完成人
     * @return 是否成功
     */
    @PutMapping("/batch-complete")
    @ApiOperation(value = "批量完成结算单", notes = "根据结算单ID列表批量完成结算单")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "settlementIds", value = "结算单ID列表", required = true, paramType = "query", dataType = "array", collectionFormat = "multi"),
        @ApiImplicitParam(name = "completedBy", value = "完成人", required = true, paramType = "query", dataType = "string")
    })
    public BaseResponse<Boolean> batchCompleteSettlement(
            @RequestParam List<Long> settlementIds,
            @RequestParam String completedBy) {
        boolean result = settlementService.batchCompleteSettlement(settlementIds, completedBy);
        return ResultUtils.success(result);
    }

    /**
     * 根据结算日期查询结算单
     * @param settlementDate 结算日期
     * @return 结算单列表
     */
    @GetMapping("/date/{settlementDate}")
    @ApiOperation(value = "根据结算日期查询结算单", notes = "根据结算日期查询所有相关的结算单")
    @ApiImplicitParam(name = "settlementDate", value = "结算日期", required = true, paramType = "path", dataType = "string", format = "yyyy-MM-dd")
    public BaseResponse<List<Settlement>> getBySettlementDate(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date settlementDate) {
        List<Settlement> settlements = settlementService.getBySettlementDate(settlementDate);
        return ResultUtils.success(settlements);
    }

    /**
     * 检查结算单号是否唯一
     * @param settlementNumber 结算单号
     * @param excludeId 排除的结算单ID
     * @return 是否唯一
     */
    @GetMapping("/check-number-unique")
    @ApiOperation(value = "检查结算单号是否唯一", notes = "检查给定的结算单号是否唯一，可排除指定ID")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "settlementNumber", value = "结算单号", required = true, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "excludeId", value = "排除的结算单ID", required = false, paramType = "query", dataType = "long")
    })
    public BaseResponse<Boolean> checkSettlementNumberUnique(
            @RequestParam String settlementNumber,
            @RequestParam(required = false) Long excludeId) {
        boolean isUnique = settlementService.isSettlementNumberUnique(settlementNumber, excludeId);
        return ResultUtils.success(isUnique);
    }

    /**
     * 获取航空公司结算统计信息
     * @param airline 航空公司代码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计信息
     */
    @GetMapping("/statistics/airline/{airline}")
    @ApiOperation(value = "获取航空公司结算统计信息", notes = "根据航空公司代码和日期范围获取结算统计信息")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "airline", value = "航空公司代码", required = true, paramType = "path", dataType = "string"),
        @ApiImplicitParam(name = "startDate", value = "开始日期", required = false, paramType = "query", dataType = "string", format = "yyyy-MM-dd"),
        @ApiImplicitParam(name = "endDate", value = "结束日期", required = false, paramType = "query", dataType = "string", format = "yyyy-MM-dd")
    })
    public BaseResponse<SettlementService.SettlementStatistics> getStatisticsByAirline(
            @PathVariable String airline,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        SettlementService.SettlementStatistics statistics =
                settlementService.getStatisticsByAirline(airline, startDate, endDate);
        return ResultUtils.success(statistics);
    }
}