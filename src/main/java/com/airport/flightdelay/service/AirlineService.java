package com.airport.flightdelay.service;

import com.airport.flightdelay.model.entity.Airline;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.cache.annotation.Cacheable;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author ASUS
 * @description 针对表【airline(航空公司表)】的数据库操作Service
 * @createDate 2025-09-17 10:07:02
 */
public interface AirlineService extends IService<Airline> {

    /**
     * 根据航空公司代码查询
     * 添加缓存注解，缓存键为航空公司代码
     */
    @Cacheable(value = "airline", key = "#airlineCode.toUpperCase()", unless = "#result == null")
    Airline getByAirlineCode(String airlineCode);

    /**
     * 根据航空公司名称查询
     */
    List<Airline> getByAirlineName(String airlineName);

    /**
     * 分页查询航空公司列表
     */
    Page<Airline> getAirlinePage(Page<Airline> page);

    /**
     * 搜索航空公司
     */
    Page<Airline> searchAirlines(Page<Airline> page, String airlineCode, String airlineName, String contactPhone);

    /**
     * 创建航空公司
     */
    Airline createAirline(Airline airline);

    /**
     * 更新航空公司信息
     */
    boolean updateAirlineInfo(Long airlineId, String contactPerson, String contactPhone, String contactEmail);

    /**
     * 更新价格标准
     */
    boolean updatePriceStandards(Long airlineId, BigDecimal economyMealPrice, BigDecimal firstClassMealPrice,
                                 BigDecimal crewMealPrice, BigDecimal accommodationPrice, BigDecimal transportPrice);

    /**
     * 批量更新价格标准
     */
    boolean batchUpdatePriceStandards(List<Long> airlineIds, String priceType, BigDecimal newPrice);

    /**
     * 验证航空公司代码是否唯一
     */
    boolean isAirlineCodeUnique(String airlineCode, Long excludeId);

    /**
     * 获取所有有效的航空公司
     */
    List<Airline> getAllValidAirlines();

    /**
     * 根据联系人信息查询
     */
    List<Airline> getByContactInfo(String contactPerson, String contactPhone);

    /**
     * 获取航空公司统计信息
     */
    AirlineStatistics getAirlineStatistics();

    /**
     * 导入航空公司数据
     */
    boolean importAirlines(List<Airline> airlineList);

    /**
     * 导出航空公司数据
     */
    List<Airline> exportAirlines();

    /**
     * 根据价格范围查询航空公司
     */
    List<Airline> getAirlinesByPriceRange(String priceType, BigDecimal minPrice, BigDecimal maxPrice);

    // 航空公司统计类
    class AirlineStatistics {
        private long totalCount;
        private long activeCount;
        private BigDecimal avgEconomyMealPrice;
        private BigDecimal avgFirstClassMealPrice;
        private BigDecimal avgCrewMealPrice;
        private BigDecimal avgAccommodationPrice;
        private BigDecimal avgTransportPrice;

        // getter和setter方法
        public long getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(long totalCount) {
            this.totalCount = totalCount;
        }

        public long getActiveCount() {
            return activeCount;
        }

        public void setActiveCount(long activeCount) {
            this.activeCount = activeCount;
        }

        public BigDecimal getAvgEconomyMealPrice() {
            return avgEconomyMealPrice;
        }

        public void setAvgEconomyMealPrice(BigDecimal avgEconomyMealPrice) {
            this.avgEconomyMealPrice = avgEconomyMealPrice;
        }

        public BigDecimal getAvgFirstClassMealPrice() {
            return avgFirstClassMealPrice;
        }

        public void setAvgFirstClassMealPrice(BigDecimal avgFirstClassMealPrice) {
            this.avgFirstClassMealPrice = avgFirstClassMealPrice;
        }

        public BigDecimal getAvgCrewMealPrice() {
            return avgCrewMealPrice;
        }

        public void setAvgCrewMealPrice(BigDecimal avgCrewMealPrice) {
            this.avgCrewMealPrice = avgCrewMealPrice;
        }

        public BigDecimal getAvgAccommodationPrice() {
            return avgAccommodationPrice;
        }

        public void setAvgAccommodationPrice(BigDecimal avgAccommodationPrice) {
            this.avgAccommodationPrice = avgAccommodationPrice;
        }

        public BigDecimal getAvgTransportPrice() {
            return avgTransportPrice;
        }

        public void setAvgTransportPrice(BigDecimal avgTransportPrice) {
            this.avgTransportPrice = avgTransportPrice;
        }
    }
}