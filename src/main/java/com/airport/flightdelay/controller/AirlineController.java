package com.airport.flightdelay.controller;

import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.model.entity.Airline;
import com.airport.flightdelay.service.AirlineService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 航空公司管理控制器
 * 提供航空公司信息的CRUD、查询、统计、导入导出等RESTful接口
 */
@RestController
@RequestMapping("/airline")  // 基础请求路径：所有接口均以 /airline 开头
@Slf4j  // 日志注解，用于打印接口访问日志
@Api(tags = "航班公司管理接口")
// 整个Controller生效
@CrossOrigin(origins = "*", maxAge = 3600)
public class AirlineController {

    // 注入航空公司服务层对象，用于调用业务逻辑
    @Resource
    private AirlineService airlineService;

    /**
     * 创建新航空公司
     * @param airline 航空公司信息（请求体），包含编码、名称、联系方式等
     * @return 创建成功的航空公司完整信息
     */
    @PostMapping("/create")
    @ApiOperation(value = "创建航空公司", notes = "根据航空公司信息创建新的航空公司")
    public BaseResponse<Airline> createAirline(@RequestBody Airline airline) {
        Airline result = airlineService.createAirline(airline);
        return ResultUtils.success(result);
    }

    /**
     * 根据航空公司编码查询单个航空公司
     * @param airlineCode 航空公司编码（路径参数），如 "CA"（中国国际航空）
     * @return 匹配的航空公司信息，若不存在则返回null
     */
    @ApiOperation(value = "根据编码查询航空公司", notes = "根据航空公司编码查询详细信息")
    @ApiImplicitParam(name = "airlineCode", value = "航空公司编码", required = true, paramType = "path", dataType = "string")
    @GetMapping("/code/{airlineCode}")
    public BaseResponse<Airline> getByAirlineCode(@PathVariable String airlineCode) {
        Airline airline = airlineService.getByAirlineCode(airlineCode);
        return ResultUtils.success(airline);
    }

    /**
     * 根据航空公司名称查询航空公司列表（支持模糊匹配）
     * @param airlineName 航空公司名称（路径参数），如 "中国国际航空"
     * @return 匹配的航空公司列表
     */
    @ApiOperation(value = "根据名称查询航空公司", notes = "根据航空公司名称查询详细信息")
    @ApiImplicitParam(name = "airlineName", value = "航空公司名称", required = true, paramType = "path", dataType = "string")
    @GetMapping("/name/{airlineName}")
    public BaseResponse<List<Airline>> getByAirlineName(@PathVariable String airlineName) {
        List<Airline> airlines = airlineService.getByAirlineName(airlineName);
        return ResultUtils.success(airlines);
    }

    /**
     * 分页查询所有航空公司
     * @param current 当前页码（默认1）
     * @param size 每页条数（默认10）
     * @return 分页后的航空公司列表
     */
    @ApiOperation(value = "分页查询航空公司", notes = "根据分页参数查询航空公司列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页码", required = false, paramType = "query", dataType = "long", defaultValue = "1"),
            @ApiImplicitParam(name = "size", value = "每页条数", required = false, paramType = "query", dataType = "long", defaultValue = "10")
    })
    @GetMapping("/page")
    public BaseResponse<Page<Airline>> getAirlinePage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<Airline> page = new Page<>(current, size);
        Page<Airline> result = airlineService.getAirlinePage(page);
        return ResultUtils.success(result);
    }

    /**
     * 多条件搜索航空公司（分页）
     * @param current 当前页码（默认1）
     * @param size 每页条数（默认10）
     * @param airlineCode 可选，航空公司编码（模糊匹配）
     * @param airlineName 可选，航空公司名称（模糊匹配）
     * @param contactPhone 可选，联系电话（模糊匹配）
     * @return 分页后的搜索结果
     */
    @ApiOperation(value = "多条件搜索航空公司", notes = "根据分页参数和多条件查询航空公司列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页码", required = false, paramType = "query", dataType = "long", defaultValue = "1"),
            @ApiImplicitParam(name = "size", value = "每页条数", required = false, paramType = "query", dataType = "long", defaultValue = "10"),
            @ApiImplicitParam(name = "airlineCode", value = "航空公司编码", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "airlineName", value = "航空公司名称", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "contactPhone", value = "联系电话", required = false, paramType = "query", dataType = "string")
    })
    @GetMapping("/search")
    public BaseResponse<Page<Airline>> searchAirlines(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String airlineCode,
            @RequestParam(required = false) String airlineName,
            @RequestParam(required = false) String contactPhone) {
        Page<Airline> page = new Page<>(current, size);
        Page<Airline> result = airlineService.searchAirlines(page, airlineCode, airlineName, contactPhone);
        return ResultUtils.success(result);
    }

    /**
     * 更新航空公司联系信息
     * @param airlineId 航空公司ID（路径参数）
     * @param contactPerson 可选，联系人姓名
     * @param contactPhone 可选，联系电话
     * @param contactEmail 可选，联系邮箱
     * @return true：更新成功；false：更新失败（如航空公司不存在）
     */
    @ApiOperation(value = "更新航空公司联系信息", notes = "根据航空公司ID更新联系信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "airlineId", value = "航空公司ID", required = true, paramType = "path", dataType = "long"),
            @ApiImplicitParam(name = "contactPerson", value = "联系人姓名", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "contactPhone", value = "联系电话", required = false, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "contactEmail", value = "联系邮箱", required = false, paramType = "query", dataType = "string")
    })
    @PutMapping("/info/{airlineId}")
    public BaseResponse<Boolean> updateAirlineInfo(
            @PathVariable Long airlineId,
            @RequestParam(required = false) String contactPerson,
            @RequestParam(required = false) String contactPhone,
            @RequestParam(required = false) String contactEmail) {
        boolean result = airlineService.updateAirlineInfo(airlineId, contactPerson, contactPhone, contactEmail);
        return ResultUtils.success(result);
    }

    /**
     * 更新航空公司价格标准
     * @param airlineId 航空公司ID（路径参数）
     * @param economyMealPrice 可选，经济舱餐食价格
     * @param firstClassMealPrice 可选，头等舱餐食价格
     * @param crewMealPrice 可选，机组餐食价格
     * @param accommodationPrice 可选，住宿补贴价格
     * @param transportPrice 可选，交通补贴价格
     * @return true：更新成功；false：更新失败
     */
    @ApiOperation(value = "更新航空公司价格标准", notes = "根据航空公司ID更新价格标准")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "airlineId", value = "航空公司ID", required = true, paramType = "path", dataType = "long"),
            @ApiImplicitParam(name = "economyMealPrice", value = "经济舱餐食价格", required = false, paramType = "query", dataType = "decimal"),
            @ApiImplicitParam(name = "firstClassMealPrice", value = "头等舱餐食价格", required = false, paramType = "query", dataType = "decimal"),
            @ApiImplicitParam(name = "crewMealPrice", value = "机组餐食价格", required = false, paramType = "query", dataType = "decimal"),
            @ApiImplicitParam(name = "accommodationPrice", value = "住宿补贴价格", required = false, paramType = "query", dataType = "decimal"),
            @ApiImplicitParam(name = "transportPrice", value = "交通补贴价格", required = false, paramType = "query", dataType = "decimal")
    })
    @PutMapping("/prices/{airlineId}")
    public BaseResponse<Boolean> updatePriceStandards(
            @PathVariable Long airlineId,
            @RequestParam(required = false) BigDecimal economyMealPrice,
            @RequestParam(required = false) BigDecimal firstClassMealPrice,
            @RequestParam(required = false) BigDecimal crewMealPrice,
            @RequestParam(required = false) BigDecimal accommodationPrice,
            @RequestParam(required = false) BigDecimal transportPrice) {
        boolean result = airlineService.updatePriceStandards(airlineId, economyMealPrice, firstClassMealPrice,
                crewMealPrice, accommodationPrice, transportPrice);
        return ResultUtils.success(result);
    }

    /**
     * 获取航空公司统计数据
     * @return 包含航空公司数量、平均价格等统计信息的AirlineStatistics对象
     */
    @GetMapping("/statistics")
    @ApiOperation(value = "获取航空公司统计数据", notes = "获取所有航空公司的统计数据，包括数量、平均价格等")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页", required = false, paramType = "query", dataType = "int"),
            @ApiImplicitParam(name = "size", value = "每页大小", required = false, paramType = "query", dataType = "int")
    })
    public BaseResponse<AirlineService.AirlineStatistics> getStatistics(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        AirlineService.AirlineStatistics statistics = airlineService.getAirlineStatistics();
        return ResultUtils.success(statistics);
    }

    /**
     * 获取所有有效的航空公司（未被禁用/删除的）
     * @return 有效航空公司列表
     */
    @GetMapping("/all-valid")
     @ApiOperation(value = "获取所有有效航空公司", notes = "获取所有未被禁用/删除的航空公司")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页", required = false, paramType = "query", dataType = "int"),
            @ApiImplicitParam(name = "size", value = "每页大小", required = false, paramType = "query", dataType = "int")
    })
    public BaseResponse<List<Airline>> getAllValidAirlines(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        List<Airline> airlines = airlineService.getAllValidAirlines();
        return ResultUtils.success(airlines);
    }

    /**
     * 检查航空公司编码是否唯一
     * @param airlineCode 待检查的航空公司编码
     * @param excludeId 可选，排除的航空公司ID（用于更新场景，避免与自身冲突）
     * @return true：编码唯一；false：编码已存在
     */
    @GetMapping("/check-code-unique")
    @ApiOperation(value = "检查航空公司代码是否唯一", notes = "检查航空公司代码是否已存在")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "airlineCode", value = "航空公司代码", required = true, paramType = "query"),
            @ApiImplicitParam(name = "excludeId", value = "排除的ID（用于更新操作）", required = false, paramType = "query")
    })
    public BaseResponse<Boolean> checkAirlineCodeUnique(
            @RequestParam String airlineCode,
            @RequestParam(required = false) Long excludeId) {
        boolean isUnique = airlineService.isAirlineCodeUnique(airlineCode, excludeId);
        return ResultUtils.success(isUnique);
    }

    /**
     * 批量导入航空公司数据
     * @param airlineList 航空公司列表（请求体）
     * @return true：导入成功；false：导入失败（如数据校验异常）
     */
    @PostMapping("/import")
    @ApiOperation(value = "批量导入航空公司数据", notes = "批量导入航空公司数据，支持Excel等文件导入")
    @ApiImplicitParam(name = "airlineList", value = "航空公司列表", required = true, paramType = "body", dataType = "List<Airline>")
    public BaseResponse<Boolean> importAirlines(@RequestBody List<Airline> airlineList) {
        boolean result = airlineService.importAirlines(airlineList);
        return ResultUtils.success(result);
    }

    /**
     * 导出所有航空公司数据
     * @return 完整的航空公司列表（用于Excel等文件导出）
     */
    @GetMapping("/export")
    @ApiOperation(value = "导出所有航空公司数据", notes = "导出所有航空公司数据，用于Excel等文件导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页", required = false, paramType = "query", dataType = "int"),
            @ApiImplicitParam(name = "size", value = "每页大小", required = false, paramType = "query", dataType = "int")
    })
    public BaseResponse<List<Airline>> exportAirlines(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        List<Airline> airlines = airlineService.exportAirlines();
        return ResultUtils.success(airlines);
    }

    /**
     * 根据价格范围查询航空公司
     * @param priceType 价格类型（如 "economyMealPrice" 经济舱餐食价格）
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @return 价格在指定范围内的航空公司列表
     */

    @GetMapping("/price-range")
    @ApiOperation(value = "根据价格范围查询航空公司", notes = "priceType支持: economy(经济舱餐食), firstClass(头等舱餐食), crew(机组餐食), accommodation(住宿), transport(交通)")
    public BaseResponse<List<Airline>> getAirlinesByPriceRange(
            @RequestParam @ApiParam(value = "价格类型: economy, firstClass, crew, accommodation, transport", required = true) String priceType,
            @RequestParam @ApiParam(value = "最低价格", required = true) BigDecimal minPrice,
            @RequestParam @ApiParam(value = "最高价格", required = true) BigDecimal maxPrice) {

        List<Airline> airlines = airlineService.getAirlinesByPriceRange(priceType, minPrice, maxPrice);
        return ResultUtils.success(airlines);
    }
}