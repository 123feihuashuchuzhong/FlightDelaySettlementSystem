package com.airport.flightdelay.service;

import com.airport.flightdelay.model.entity.Flight;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;

/**
 * @author ASUS
 * @description 针对表【flight(航班信息表)】的数据库操作Service
 * @createDate 2025-09-17 10:09:57
 */
public interface FlightService extends IService<Flight> {

    /**
     * 根据航班号查询航班
     */
    Flight getByFlightNumber(String flightNumber);

    /**
     * 根据航空公司查询航班列表
     */
    List<Flight> getByAirline(String airline);

    /**
     * 根据机场查询航班
     */
    List<Flight> getByAirport(String airport);

    /**
     * 查询延误航班
     */
    List<Flight> getDelayedFlights();

    /**
     * 根据时间范围查询航班
     */
    List<Flight> getFlightsByTimeRange(Date startTime, Date endTime);

    /**
     * 分页查询航班信息
     */
    Page<Flight> getFlightPage(Page<Flight> page);

    /**
     * 根据状态查询航班
     */
    List<Flight> getByStatus(String status);

    /**
     * 更新航班延误状态
     */
    boolean updateDelayStatus(Long flightId, Integer delayMinutes, String delayReason, String status);

    /**
     * 批量更新航班状态
     */
    boolean batchUpdateStatus(List<Long> flightIds, String status);

    /**
     * 获取今日航班统计
     */
    FlightStatistics getTodayFlightStatistics();

    /**
     * 根据航班号和日期查询航班
     */
    Flight getByFlightNumberAndDate(String flightNumber, Date flightDate);

    /**
     * 查询需要检查延误的航班
     */
    List<Flight> getFlightsNeedDelayCheck(Date currentTime);

    /**
     * 根据航班ID列表查询航班
     */
    List<Flight> getFlightsByIds(List<Long> flightIds);

    /**
     * 搜索航班（综合条件查询）
     */
    Page<Flight> searchFlights(Page<Flight> page, String flightNumber, String airline,
                               String airport, String route, Date startTime, Date endTime);

    /**
     * 更新航班实际时间
     */
    boolean updateActualTime(Long flightId, Date actualTime);

    /**
     * 根据延误分钟数查询航班
     */
    List<Flight> getFlightsByDelayMinutes(Integer minDelayMinutes);

    // 内部统计类
    class FlightStatistics {
        private long totalFlights;
        private long delayedFlights;
        private long cancelledFlights;
        private long onTimeFlights;
        private long departedFlights;
        private long arrivedFlights;

        // getter和setter方法
        public long getTotalFlights() {
            return totalFlights;
        }

        public void setTotalFlights(long totalFlights) {
            this.totalFlights = totalFlights;
        }

        public long getDelayedFlights() {
            return delayedFlights;
        }

        public void setDelayedFlights(long delayedFlights) {
            this.delayedFlights = delayedFlights;
        }

        public long getCancelledFlights() {
            return cancelledFlights;
        }

        public void setCancelledFlights(long cancelledFlights) {
            this.cancelledFlights = cancelledFlights;
        }

        public long getOnTimeFlights() {
            return onTimeFlights;
        }

        public void setOnTimeFlights(long onTimeFlights) {
            this.onTimeFlights = onTimeFlights;
        }

        public long getDepartedFlights() {
            return departedFlights;
        }

        public void setDepartedFlights(long departedFlights) {
            this.departedFlights = departedFlights;
        }

        public long getArrivedFlights() {
            return arrivedFlights;
        }

        public void setArrivedFlights(long arrivedFlights) {
            this.arrivedFlights = arrivedFlights;
        }
    }
}