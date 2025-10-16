package com.airport.flightdelay.service.impl;

import com.airport.flightdelay.constant.AirlineConstant;
import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.airport.flightdelay.mapper.AirlineMapper;
import com.airport.flightdelay.model.entity.Airline;
import com.airport.flightdelay.service.AirlineService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ASUS
 * @description 针对表【airline(航空公司表)】的数据库操作Service实现
 * @createDate 2025-09-17 10:07:02
 */
/**
 * 航空公司业务逻辑实现类
 * 处理航空公司信息的CRUD、查询、统计分析、批量导入导出等核心业务逻辑，包含数据校验、业务规则校验及数据库交互
 * 继承MyBatis-Plus的ServiceImpl，复用基础CRUD方法，同时扩展自定义业务逻辑
 */
@Slf4j
@Service
public class AirlineServiceImpl extends ServiceImpl<AirlineMapper, Airline>
        implements AirlineService {

    /**
     * 根据航空公司代码查询航空公司信息
     * @param airlineCode 航空公司代码（如"CA"），不允许为空
     * @return 匹配的未删除航空公司实体，不存在则返回null
     * @throws BusinessException 若航空公司代码为空，抛出参数错误异常
     */
    @Override
    public Airline getByAirlineCode(String airlineCode) {
        if (!StringUtils.hasText(airlineCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司代码不能为空");
        }

        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("airlineCode", airlineCode.toUpperCase())
                .eq("isDelete", AirlineConstant.NOT_DELETED);

        return this.getOne(queryWrapper);
    }
    /**
     * 根据航空公司名称模糊查询列表
     * @param airlineName 航空公司名称（支持部分匹配），不允许为空
     * @return 匹配的未删除航空公司列表，按代码升序排序
     * @throws BusinessException 若名称为空，抛出参数错误异常
     */
    @Override
    public List<Airline> getByAirlineName(String airlineName) {
        if (!StringUtils.hasText(airlineName)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司名称不能为空");
        }

        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("airlineName", airlineName)
                .eq("isDelete", AirlineConstant.NOT_DELETED)
                .orderByAsc("airlineCode");

        return this.list(queryWrapper);
    }
    /**
     * 分页查询航空公司列表
     * @param page 分页参数，包含当前页、每页数量等信息
     * @return 分页结果，包含总记录数、当前页数据列表
     */
    @Override
    public Page<Airline> getAirlinePage(Page<Airline> page) {
        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", AirlineConstant.NOT_DELETED)
                .orderByAsc("airlineCode");

        return this.page(page, queryWrapper);
    }
    /**
     * 分页查询航空公司列表，支持根据代码、名称、联系电话模糊查询
     * @param page 分页参数，包含当前页、每页数量等信息
     * @param airlineCode 航空公司代码（支持模糊查询），可选
     * @param airlineName 航空公司名称（支持模糊查询），可选
     * @param contactPhone 联系电话（支持模糊查询），可选
     * @return 分页结果，包含总记录数、当前页数据列表
     */
    @Override
    public Page<Airline> searchAirlines(Page<Airline> page, String airlineCode, String airlineName, String contactPhone) {
        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", AirlineConstant.NOT_DELETED);

        if (StringUtils.hasText(airlineCode)) {
            queryWrapper.like("airlineCode", airlineCode.toUpperCase());
        }
        if (StringUtils.hasText(airlineName)) {
            queryWrapper.like("airlineName", airlineName);
        }
        if (StringUtils.hasText(contactPhone)) {
            queryWrapper.like("contactPhone", contactPhone);
        }

        queryWrapper.orderByAsc("airlineCode");

        return this.page(page, queryWrapper);
    }
    /**
     * 创建航空公司
     * @param airline 航空公司实体，包含航空公司代码、名称、联系人、联系电话、联系邮箱、餐食价格、住宿价格、交通价格等信息
     * @return 创建成功的航空公司实体
     * @throws BusinessException 若参数错误（如必填字段为空、航空公司代码重复），抛出业务异常
     */
    @Override
    @CacheEvict(value = "airline", key = "#airline.airlineCode.toUpperCase()")
    public Airline createAirline(Airline airline) {
        // 验证必填字段
        if (airline == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司信息不能为空");
        }
        if (!StringUtils.hasText(airline.getAirlineCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司代码不能为空");
        }
        if (!StringUtils.hasText(airline.getAirlineName())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司名称不能为空");
        }

        // 验证航空公司代码唯一性
        if (!isAirlineCodeUnique(airline.getAirlineCode(), null)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司代码已存在");
        }

        // 设置默认值
        airline.setAirlineCode(airline.getAirlineCode().toUpperCase());
        if (airline.getEconomyMealPrice() == null) {
            airline.setEconomyMealPrice(BigDecimal.ZERO);
        }
        if (airline.getFirstClassMealPrice() == null) {
            airline.setFirstClassMealPrice(BigDecimal.ZERO);
        }
        if (airline.getCrewMealPrice() == null) {
            airline.setCrewMealPrice(BigDecimal.ZERO);
        }
        if (airline.getAccommodationPrice() == null) {
            airline.setAccommodationPrice(BigDecimal.ZERO);
        }
        if (airline.getTransportPrice() == null) {
            airline.setTransportPrice(BigDecimal.ZERO);
        }

        airline.setCreateTime(new Date());
        airline.setUpdateTime(new Date());
        airline.setIsDelete(AirlineConstant.NOT_DELETED);

        this.save(airline);
        log.info("创建航空公司成功，航空公司代码：{}", airline.getAirlineCode());
        return airline;
    }
    /**
     * 更新航空公司信息
     * @param airlineId 航空公司ID，用于定位要更新的航空公司
     * @param contactPerson 联系人，可选，若有值则更新
     * @param contactPhone 联系电话，可选，若有值则更新
     * @param contactEmail 联系邮箱，可选，若有值则更新
     * @return 更新成功返回true，否则返回false
     * @throws BusinessException 若航空公司不存在或已被删除，抛出业务异常
     */
    @Override
    @CacheEvict(value = "airline", allEntries = true) // 更新信息时清除所有缓存
    public boolean updateAirlineInfo(Long airlineId, String contactPerson, String contactPhone, String contactEmail) {
        Airline airline = this.getById(airlineId);
        if (airline == null || airline.getIsDelete() == AirlineConstant.DELETED) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "航空公司不存在");
        }

        if (StringUtils.hasText(contactPerson)) {
            airline.setContactPerson(contactPerson);//联系人
        }
        if (StringUtils.hasText(contactPhone)) {
            airline.setContactPhone(contactPhone);
        }
        if (StringUtils.hasText(contactEmail)) {
            airline.setContactEmail(contactEmail);
        }

        airline.setUpdateTime(new Date());

        return this.updateById(airline);
    }
    /**
     * 更新航空公司的价格标准
     * @param airlineId 航空公司ID，用于定位要更新的航空公司
     * @param economyMealPrice 经济舱餐食标准价格，可选，若有值则更新
     * @param firstClassMealPrice 头等舱餐食标准价格，可选，若有值则更新
     * @param crewMealPrice 机组餐食标准价格，可选，若有值则更新
     * @param accommodationPrice 住宿标准价格，可选，若有值则更新
     * @param transportPrice 交通标准价格，可选，若有值则更新
     * @return 更新成功返回true，否则返回false
     * @throws BusinessException 若航空公司不存在或已被删除，抛出业务异常
     */
    @Override
    @CacheEvict(value = "airline", allEntries = true) // 更新价格时清除所有缓存
    public boolean updatePriceStandards(Long airlineId, BigDecimal economyMealPrice, BigDecimal firstClassMealPrice,
                                        BigDecimal crewMealPrice, BigDecimal accommodationPrice, BigDecimal transportPrice) {
        Airline airline = this.getById(airlineId);
        if (airline == null || airline.getIsDelete() == AirlineConstant.DELETED) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "航空公司不存在");
        }

        if (economyMealPrice != null) {
            airline.setEconomyMealPrice(economyMealPrice);
        }
        if (firstClassMealPrice != null) {
            airline.setFirstClassMealPrice(firstClassMealPrice);
        }
        if (crewMealPrice != null) {
            airline.setCrewMealPrice(crewMealPrice);
        }
        if (accommodationPrice != null) {
            airline.setAccommodationPrice(accommodationPrice);
        }
        if (transportPrice != null) {
            airline.setTransportPrice(transportPrice);
        }

        airline.setUpdateTime(new Date());

        return this.updateById(airline);
    }
    /**
     * 批量更新航空公司的价格标准
     * @param airlineIds 航空公司ID列表，用于定位要更新的航空公司
     * @param priceType 价格类型，可选值包括：ECONOMY_MEAL（经济舱餐食）、FIRST_CLASS_MEAL（头等舱餐食）、CREW_MEAL（机组餐食）、ACCOMMODATION（住宿）、TRANSPORT（交通）
     * @param newPrice 新的价格标准，若有值则更新
     * @return 更新成功返回true，否则返回false
     * @throws BusinessException 若航空公司不存在或已被删除，抛出业务异常
     */
    @Override
    public boolean batchUpdatePriceStandards(List<Long> airlineIds, String priceType, BigDecimal newPrice) {
        if (CollectionUtils.isEmpty(airlineIds)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司ID列表不能为空");
        }
        if (!StringUtils.hasText(priceType) || newPrice == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "价格类型和新价格不能为空");
        }

        List<Airline> updateList = airlineIds.stream().map(airlineId -> {
            Airline airline = new Airline();
            airline.setAirlineid(airlineId);

            switch (priceType.toUpperCase()) {
                case "ECONOMY_MEAL":
                    airline.setEconomyMealPrice(newPrice);
                    break;
                case "FIRST_CLASS_MEAL":
                    airline.setFirstClassMealPrice(newPrice);
                    break;
                case "CREW_MEAL":
                    airline.setCrewMealPrice(newPrice);
                    break;
                case "ACCOMMODATION":
                    airline.setAccommodationPrice(newPrice);
                    break;
                case "TRANSPORT":
                    airline.setTransportPrice(newPrice);
                    break;
                default:
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "不支持的价格类型");
            }

            airline.setUpdateTime(new Date());
            return airline;
        }).collect(Collectors.toList());

        return this.updateBatchById(updateList);
    }
    /**
     * 检查航空公司代码是否唯一
     * @param airlineCode 航空公司代码，用于检查唯一性
     * @param excludeId 排除的航空公司ID，若指定则在检查时排除该ID对应的航空公司
     * @return 如果代码唯一则返回true，否则返回false
     */
    @Override
    public boolean isAirlineCodeUnique(String airlineCode, Long excludeId) {
        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("airlineCode", airlineCode.toUpperCase())
                .eq("isDelete", AirlineConstant.NOT_DELETED);

        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }

        return this.count(queryWrapper) == 0;
    }

    /**
     * 获取所有有效航空公司
     * @return 有效航空公司列表，按航空公司代码升序排序
     */
    @Override
    public List<Airline> getAllValidAirlines() {
        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", AirlineConstant.NOT_DELETED)
                .orderByAsc("airlineCode");

        return this.list(queryWrapper);
    }
    /**
     * 根据联系人信息获取航空公司列表
     * @param contactPerson 联系人姓名，可选，若有值则根据姓名模糊查询
     * @param contactPhone 联系人电话，可选，若有值则根据电话模糊查询
     * @return 符合条件的航空公司列表，按航空公司代码升序排序
     */
    @Override
    public List<Airline> getByContactInfo(String contactPerson, String contactPhone) {
        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", AirlineConstant.NOT_DELETED);

        if (StringUtils.hasText(contactPerson)) {
            queryWrapper.like("contactPerson", contactPerson);
        }
        if (StringUtils.hasText(contactPhone)) {
            queryWrapper.like("contactPhone", contactPhone);
        }

        queryWrapper.orderByAsc("airlineCode");

        return this.list(queryWrapper);
    }
    /**
     * 获取航空公司统计信息
     * @return 航空公司统计信息，包括总数量、有效数量、平均价格等
     */
    @Override
    public AirlineStatistics getAirlineStatistics() {
        List<Airline> airlines = getAllValidAirlines();

        AirlineStatistics statistics = new AirlineStatistics();
        statistics.setTotalCount(airlines.size());
        statistics.setActiveCount(airlines.stream()
                .filter(airline -> hasContactInfo(airline))
                .count());

        // 计算平均价格
        statistics.setAvgEconomyMealPrice(calculateAveragePrice(airlines, Airline::getEconomyMealPrice));
        statistics.setAvgFirstClassMealPrice(calculateAveragePrice(airlines, Airline::getFirstClassMealPrice));
        statistics.setAvgCrewMealPrice(calculateAveragePrice(airlines, Airline::getCrewMealPrice));
        statistics.setAvgAccommodationPrice(calculateAveragePrice(airlines, Airline::getAccommodationPrice));
        statistics.setAvgTransportPrice(calculateAveragePrice(airlines, Airline::getTransportPrice));

        return statistics;
    }
    /**
     * 导入航空公司数据
     * @param airlineList 航空公司数据列表，包含要导入的航空公司信息
     * @return 如果导入成功则返回true，否则返回false
     * @throws BusinessException 若导入数据为空、代码或名称为空、或存在重复的航空公司代码，则抛出业务异常
     */
    @Override
    public boolean importAirlines(List<Airline> airlineList) {
        if (CollectionUtils.isEmpty(airlineList)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "导入数据不能为空");
        }

        // 验证和预处理数据
        for (Airline airline : airlineList) {
            if (!StringUtils.hasText(airline.getAirlineCode()) || !StringUtils.hasText(airline.getAirlineName())) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司代码和名称不能为空");
            }

            airline.setAirlineCode(airline.getAirlineCode().toUpperCase());
            airline.setCreateTime(new Date());
            airline.setUpdateTime(new Date());
            airline.setIsDelete(AirlineConstant.NOT_DELETED);

            setDefaultPrices(airline);
        }

        return this.saveBatch(airlineList);
    }
    /**
     * 导出所有有效航空公司数据
     * @return 有效航空公司列表，按航空公司代码升序排序
     */
    @Override
    public List<Airline> exportAirlines() {
        return getAllValidAirlines();
    }
    /**
     * 根据价格范围获取航空公司列表
     * @param priceType 价格类型，可选值：economyMealPrice、firstClassMealPrice、crewMealPrice、accommodationPrice、transportPrice
     * @param minPrice 最小价格，必须小于等于maxPrice
     * @param maxPrice 最大价格，必须大于等于minPrice
     * @return 符合价格范围的航空公司列表，按航空公司代码升序排序
     * @throws BusinessException 若价格类型为空、或价格范围为空、或最小价格大于最大价格，则抛出业务异常
     */
    @Override
    public List<Airline> getAirlinesByPriceRange(String priceType, BigDecimal minPrice, BigDecimal maxPrice) {
        if (!StringUtils.hasText(priceType) || minPrice == null || maxPrice == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "价格类型和价格范围不能为空");
        }

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "最小价格不能大于最大价格");
        }

        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", AirlineConstant.NOT_DELETED)
                .between(getPriceColumn(priceType), minPrice, maxPrice)
                .orderByAsc("airlineCode");

        return this.list(queryWrapper);
    }

    /**
     * 检查是否有联系信息
     */
    private boolean hasContactInfo(Airline airline) {
        return StringUtils.hasText(airline.getContactPerson()) &&
                StringUtils.hasText(airline.getContactPhone());
    }

    /**
     * 计算平均价格
     */
    private BigDecimal calculateAveragePrice(List<Airline> airlines, java.util.function.Function<Airline, BigDecimal> priceExtractor) {
        List<BigDecimal> prices = airlines.stream()
                .map(priceExtractor)
                .filter(price -> price != null && price.compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());

        if (prices.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal sum = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(prices.size()), 2, RoundingMode.HALF_UP);
    }

    /**
     * 设置默认价格
     */
    private void setDefaultPrices(Airline airline) {
        if (airline.getEconomyMealPrice() == null) {
            airline.setEconomyMealPrice(BigDecimal.ZERO);
        }
        if (airline.getFirstClassMealPrice() == null) {
            airline.setFirstClassMealPrice(BigDecimal.ZERO);
        }
        if (airline.getCrewMealPrice() == null) {
            airline.setCrewMealPrice(BigDecimal.ZERO);
        }
        if (airline.getAccommodationPrice() == null) {
            airline.setAccommodationPrice(BigDecimal.ZERO);
        }
        if (airline.getTransportPrice() == null) {
            airline.setTransportPrice(BigDecimal.ZERO);
        }
    }

    /**
     * 获取价格字段名
     */
    /**
     * 获取价格字段名 - 修正版本
     */
    private String getPriceColumn(String priceType) {
        switch (priceType.toUpperCase()) {
            case "ECONOMY":
            case "ECONOMYMEALPRICE":
            case "ECONOMY_MEAL":  // 支持多种输入格式
                return "economyMealPrice";  // 改为驼峰命名，与数据库列名一致

            case "FIRSTCLASS":
            case "FIRSTCLASSPRICE":
            case "FIRST_CLASS_MEAL":
                return "firstClassMealPrice";

            case "CREW":
            case "CREWMEALPRICE":
            case "CREW_MEAL":
                return "crewMealPrice";

            case "ACCOMMODATION":
            case "ACCOMMODATIONPRICE":
                return "accommodationPrice";

            case "TRANSPORT":
            case "TRANSPORTPRICE":
                return "transportPrice";

            default:
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "不支持的价格类型: " + priceType);
        }
    }

    /**
     * 根据航空公司代码列表查询
     */
    public List<Airline> getByAirlineCodes(List<String> airlineCodes) {
        if (CollectionUtils.isEmpty(airlineCodes)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司代码列表不能为空");
        }

        List<String> upperCaseCodes = airlineCodes.stream()
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        QueryWrapper<Airline> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("airlineCode", upperCaseCodes)
                .eq("isDelete", AirlineConstant.NOT_DELETED)
                .orderByAsc("airlineCode");

        return this.list(queryWrapper);
    }

    /**
     * 更新航空公司基础信息
     */
    public boolean updateAirlineBasicInfo(Long airlineId, String airlineName, String contactPerson,
                                          String contactPhone, String contactEmail) {
        Airline airline = this.getById(airlineId);
        if (airline == null || airline.getIsDelete() == AirlineConstant.DELETED) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "航空公司不存在");
        }

        if (StringUtils.hasText(airlineName)) {
            airline.setAirlineName(airlineName);
        }
        if (StringUtils.hasText(contactPerson)) {
            airline.setContactPerson(contactPerson);
        }
        if (StringUtils.hasText(contactPhone)) {
            airline.setContactPhone(contactPhone);
        }
        if (StringUtils.hasText(contactEmail)) {
            airline.setContactEmail(contactEmail);
        }

        airline.setUpdateTime(new Date());

        return this.updateById(airline);
    }

    /**
     * 获取价格统计信息
     */
    public PriceStatistics getPriceStatistics() {
        List<Airline> airlines = getAllValidAirlines();

        PriceStatistics statistics = new PriceStatistics();

        if (!airlines.isEmpty()) {
            // 经济舱餐食价格统计
            List<BigDecimal> economyPrices = airlines.stream()
                    .map(Airline::getEconomyMealPrice)
                    .filter(price -> price != null && price.compareTo(BigDecimal.ZERO) > 0)
                    .collect(Collectors.toList());

            if (!economyPrices.isEmpty()) {
                statistics.setMinEconomyPrice(economyPrices.stream().min(BigDecimal::compareTo).get());
                statistics.setMaxEconomyPrice(economyPrices.stream().max(BigDecimal::compareTo).get());
                statistics.setAvgEconomyPrice(calculateAverage(economyPrices));
            }

            // 可以继续添加其他价格类型的统计...
        }

        return statistics;
    }

    /**
     * 计算平均值
     */
    private BigDecimal calculateAverage(List<BigDecimal> prices) {
        BigDecimal sum = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(prices.size()), 2, RoundingMode.HALF_UP);
    }

    /**
     * 价格统计内部类
     */
    public static class PriceStatistics {
        private BigDecimal minEconomyPrice;
        private BigDecimal maxEconomyPrice;
        private BigDecimal avgEconomyPrice;

        // getter和setter方法
        public BigDecimal getMinEconomyPrice() {
            return minEconomyPrice;
        }

        public void setMinEconomyPrice(BigDecimal minEconomyPrice) {
            this.minEconomyPrice = minEconomyPrice;
        }

        public BigDecimal getMaxEconomyPrice() {
            return maxEconomyPrice;
        }

        public void setMaxEconomyPrice(BigDecimal maxEconomyPrice) {
            this.maxEconomyPrice = maxEconomyPrice;
        }

        public BigDecimal getAvgEconomyPrice() {
            return avgEconomyPrice;
        }

        public void setAvgEconomyPrice(BigDecimal avgEconomyPrice) {
            this.avgEconomyPrice = avgEconomyPrice;
        }
    }
}