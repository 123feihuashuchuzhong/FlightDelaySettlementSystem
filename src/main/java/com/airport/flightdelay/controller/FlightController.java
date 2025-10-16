package com.airport.flightdelay.controller;

import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.model.entity.Flight;
import com.airport.flightdelay.service.FlightService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/flight")
@Slf4j
@Api(tags = "航班管理接口")      // Swagger 标签
// 整个Controller生效
@CrossOrigin(origins = "*", maxAge = 3600)
public class FlightController {

    @Resource
    private FlightService flightService;

    @ApiOperation(value = "根据航班号查询航班", notes = "根据航班号查询航班详情")
    @ApiImplicitParam(name = "flightNumber", value = "航班号", required = true, paramType = "path", dataType = "String")
    @GetMapping("/number/{flightNumber}")
    public BaseResponse<Flight> getByFlightNumber(@PathVariable String flightNumber) {
        Flight flight = flightService.getByFlightNumber(flightNumber);
        return ResultUtils.success(flight);
    }

    @ApiOperation(value = "根据航空公司查询航班", notes = "根据航空公司查询所有航班")
    @ApiImplicitParam(name = "airline", value = "航空公司", required = true, paramType = "path", dataType = "String")
    @GetMapping("/airline/{airline}")
    public BaseResponse<List<Flight>> getByAirline(@PathVariable String airline) {
        List<Flight> flights = flightService.getByAirline(airline);
        return ResultUtils.success(flights);
    }

    @ApiOperation(value = "根据机场查询航班", notes = "根据机场查询所有航班")
    @ApiImplicitParam(name = "airport", value = "机场", required = true, paramType = "path", dataType = "String")
    @GetMapping("/airport/{airport}")
    public BaseResponse<List<Flight>> getByAirport(@PathVariable String airport) {
        List<Flight> flights = flightService.getByAirport(airport);
        return ResultUtils.success(flights);
    }

    @ApiOperation(value = "查询延误航班", notes = "查询所有延误航班")
    @GetMapping("/delayed")
    public BaseResponse<List<Flight>> getDelayedFlights() {
        List<Flight> flights = flightService.getDelayedFlights();
        return ResultUtils.success(flights);
    }

    @ApiOperation(value = "分页查询航班", notes = "分页查询所有航班")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "current", value = "当前页码", required = true, paramType = "query", dataType = "long"),
        @ApiImplicitParam(name = "size", value = "每页数量", required = true, paramType = "query", dataType = "long")
    })
    @GetMapping("/page")
    public BaseResponse<Page<Flight>> getFlightPage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<Flight> page = new Page<>(current, size);
        Page<Flight> result = flightService.getFlightPage(page);
        return ResultUtils.success(result);
    }

    @ApiOperation(value = "查询今日航班统计", notes = "查询今日所有航班的统计信息")
    @GetMapping("/statistics/today")
    public BaseResponse<FlightService.FlightStatistics> getTodayStatistics() {
        FlightService.FlightStatistics statistics = flightService.getTodayFlightStatistics();
        return ResultUtils.success(statistics);
    }

    @ApiOperation(value = "更新航班延误状态", notes = "更新航班的延误状态、延误分钟数、延误原因和最终状态")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "flightId", value = "航班ID", required = true, paramType = "path", dataType = "long"),
        @ApiImplicitParam(name = "delayMinutes", value = "延误分钟数", required = true, paramType = "query", dataType = "integer"),
        @ApiImplicitParam(name = "delayReason", value = "延误原因", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "status", value = "最终状态", required = false, paramType = "query", dataType = "string")
    })
    @PutMapping("/delay/{flightId}")
    public BaseResponse<Boolean> updateDelayStatus(
            @PathVariable Long flightId,
            @RequestParam Integer delayMinutes,
            @RequestParam(required = false) String delayReason,
            @RequestParam(required = false) String status) {
        boolean result = flightService.updateDelayStatus(flightId, delayMinutes, delayReason, status);
        return ResultUtils.success(result);
    }

    @ApiOperation(value = "更新航班实际起飞时间", notes = "更新航班的实际起飞时间")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "flightId", value = "航班ID", required = true, paramType = "path", dataType = "long"),
        @ApiImplicitParam(name = "actualTime", value = "实际起飞时间", required = true, paramType = "query", dataType = "string", format = "date-time")
    })
    @PutMapping("/actual-time/{flightId}")
    public BaseResponse<Boolean> updateActualTime(
            @PathVariable Long flightId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date actualTime) {
        boolean result = flightService.updateActualTime(flightId, actualTime);
        return ResultUtils.success(result);
    }


    @ApiOperation(value = "搜索航班", notes = "根据航班号、航空公司、机场、航线、起飞时间范围查询航班")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "current", value = "当前页码", required = true, paramType = "query", dataType = "long"),
        @ApiImplicitParam(name = "size", value = "每页数量", required = true, paramType = "query", dataType = "long"),
        @ApiImplicitParam(name = "flightNumber", value = "航班号", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "airline", value = "航空公司", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "airport", value = "机场", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "route", value = "航线", required = false, paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "startTime", value = "起飞时间开始", required = false, paramType = "query", dataType = "string", format = "date-time"),
        @ApiImplicitParam(name = "endTime", value = "起飞时间结束", required = false, paramType = "query", dataType = "string", format = "date-time")
    })
    @GetMapping("/search")
    public BaseResponse<Page<Flight>> searchFlights(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) String airline,
            @RequestParam(required = false) String airport,
            @RequestParam(required = false) String route,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {
        Page<Flight> page = new Page<>(current, size);
        Page<Flight> result = flightService.searchFlights(page, flightNumber, airline, 
                airport, route, startTime, endTime);
        return ResultUtils.success(result);
    }


    @ApiOperation(value = "根据延误分钟数查询航班", notes = "根据延误分钟数查询延误超过指定分钟数的航班")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "minDelayMinutes", value = "最小延误分钟数", required = true, paramType = "query", dataType = "integer")
    })
    @GetMapping("/delay-minutes")
    public BaseResponse<List<Flight>> getFlightsByDelayMinutes(
            @RequestParam Integer minDelayMinutes) {
        List<Flight> flights = flightService.getFlightsByDelayMinutes(minDelayMinutes);
        return ResultUtils.success(flights);
    }


    @ApiOperation(value = "根据最终状态查询航班", notes = "根据最终状态查询航班列表")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "status", value = "最终状态", required = true, paramType = "path", dataType = "string")
    })
    @GetMapping("/status/{status}")
    public BaseResponse<List<Flight>> getByStatus(@PathVariable String status) {
        List<Flight> flights = flightService.getByStatus(status);
        return ResultUtils.success(flights);
    }


    @ApiOperation(value = "批量更新航班状态", notes = "根据航班ID列表批量更新航班状态")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "flightIds", value = "航班ID列表", required = true, paramType = "query", dataType = "array"),
        @ApiImplicitParam(name = "status", value = "最终状态", required = true, paramType = "query", dataType = "string")
    })
    @PostMapping("/batch-status")
    public BaseResponse<Boolean> batchUpdateStatus(
            @RequestParam List<Long> flightIds,
            @RequestParam String status) {
        boolean result = flightService.batchUpdateStatus(flightIds, status);
        return ResultUtils.success(result);
    }
}