package com.airport.flightdelay.service.impl;

import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.airport.flightdelay.mapper.FlightMapper;
import com.airport.flightdelay.model.entity.Flight;
import com.airport.flightdelay.service.FlightService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author ASUS
 * @description 针对表【flight(航班信息表)】的数据库操作Service实现
 * @createDate 2025-09-17 10:09:57
 */


@Slf4j
@Service
public class FlightServiceImpl extends ServiceImpl<FlightMapper, Flight>
        implements FlightService {
    /**
     * 根据航班号获取航班信息
     * @param flightNumber 航班号
     * @return 航班信息
     */
    @Override
    public Flight getByFlightNumber(String flightNumber) {
        if (!StringUtils.hasText(flightNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班号不能为空");
        }

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("flightNumber", flightNumber)
                .eq("isDelete", 0);

        return this.getOne(queryWrapper);
    }
    /**
     * 根据航空公司获取航班列表
     * @param airline 航空公司
     * @return 航班列表
     */
    @Override
    public List<Flight> getByAirline(String airline) {
        if (!StringUtils.hasText(airline)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航空公司不能为空");
        }

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("airline", airline)
                .eq("isDelete", 0)
                .orderByAsc("scheduledTime");

        return this.list(queryWrapper);
    }
    /**
     * 根据机场获取航班列表
     * @param airport 机场
     * @return 航班列表
     */
    @Override
    public List<Flight> getByAirport(String airport) {
        if (!StringUtils.hasText(airport)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "机场不能为空");
        }

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("airport", airport)
                .eq("isDelete", 0)
                .orderByAsc("scheduledTime");

        return this.list(queryWrapper);
    }
    /**
     * 获取延误航班列表
     * @return 延误航班列表
     */
    @Override
    public List<Flight> getDelayedFlights() {
        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.gt("delayMinutes", 0)
                .eq("isDelete", 0)
                .orderByDesc("delayMinutes");

        return this.list(queryWrapper);
    }
    /**
     * 根据时间范围获取航班列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 航班列表
     */
    @Override
    public List<Flight> getFlightsByTimeRange(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "时间范围不能为空");
        }

        if (startTime.after(endTime)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "开始时间不能晚于结束时间");
        }

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("scheduledTime", startTime, endTime)
                .eq("isDelete", 0)
                .orderByAsc("scheduledTime");

        return this.list(queryWrapper);
    }
    /**
     * 获取航班分页列表
     * @param page 分页信息
     * @return 航班分页列表
     */
    @Override
    public Page<Flight> getFlightPage(Page<Flight> page) {
        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0)
                .orderByAsc("scheduledTime");

        return this.page(page, queryWrapper);
    }
    /**
     * 根据航班状态获取航班列表
     * @param status 航班状态
     * @return 航班列表
     */
    @Override
    public List<Flight> getByStatus(String status) {
        if (!StringUtils.hasText(status)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班状态不能为空");
        }

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", status)
                .eq("isDelete", 0)
                .orderByAsc("scheduledTime");

        return this.list(queryWrapper);
    }
    /**
     * 更新航班延误状态
     * @param flightId 航班ID
     * @param delayMinutes 延误分钟数
     * @param delayReason 延误原因
     * @param status 航班状态
     * @return 是否更新成功
     */
    @Override
    public boolean updateDelayStatus(Long flightId, Integer delayMinutes, String delayReason, String status) {
        Flight flight = this.getById(flightId);
        if (flight == null || flight.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "航班不存在");
        }

        flight.setDelayMinutes(delayMinutes);
        flight.setDelayReason(delayReason);
        if (StringUtils.hasText(status)) {
            flight.setStatus(status);
        }

        // 如果设置了延误时间，更新实际时间
        if (delayMinutes != null && delayMinutes > 0 && flight.getScheduledTime() != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(flight.getScheduledTime());
            calendar.add(Calendar.MINUTE, delayMinutes);
            flight.setActualTime(calendar.getTime());
        }

        return this.updateById(flight);
    }
    /**
     * 批量更新航班状态
     * @param flightIds 航班ID列表
     * @param status 航班状态
     * @return 是否更新成功
     */
    @Override
    public boolean batchUpdateStatus(List<Long> flightIds, String status) {
        if (CollectionUtils.isEmpty(flightIds)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班ID列表不能为空");
        }

        if (!StringUtils.hasText(status)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态不能为空");
        }

        List<Flight> updateList = flightIds.stream().map(flightId -> {
            Flight flight = new Flight();
            flight.setFlightId(flightId);
            flight.setStatus(status);
            flight.setUpdateTime(new Date());
            return flight;
        }).collect(java.util.stream.Collectors.toList());

        return this.updateBatchById(updateList);
    }
    /**
     * 获取今日航班统计信息
     * @return 今日航班统计信息
     */
    @Override
    public FlightStatistics getTodayFlightStatistics() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date todayStart = calendar.getTime();

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date todayEnd = calendar.getTime();

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("scheduledTime", todayStart, todayEnd)
                .eq("isDelete", 0);

        List<Flight> todayFlights = this.list(queryWrapper);

        FlightStatistics statistics = new FlightStatistics();
        statistics.setTotalFlights(todayFlights.size());
        statistics.setDelayedFlights(todayFlights.stream()
                .filter(flight -> flight.getDelayMinutes() != null && flight.getDelayMinutes() > 0)
                .count());
        statistics.setCancelledFlights(todayFlights.stream()
                .filter(flight -> "CANCELLED".equals(flight.getStatus()))
                .count());
        statistics.setOnTimeFlights(todayFlights.stream()
                .filter(flight -> (flight.getDelayMinutes() == null || flight.getDelayMinutes() == 0)
                        && !"CANCELLED".equals(flight.getStatus()))
                .count());
        statistics.setDepartedFlights(todayFlights.stream()
                .filter(flight -> "DEPARTED".equals(flight.getStatus()))
                .count());
        statistics.setArrivedFlights(todayFlights.stream()
                .filter(flight -> "ARRIVED".equals(flight.getStatus()))
                .count());

        return statistics;
    }
    /**
     * 根据航班号和日期获取航班信息
     * @param flightNumber 航班号
     * @param flightDate 航班日期
     * @return 航班信息
     */
    @Override
    public Flight getByFlightNumberAndDate(String flightNumber, Date flightDate) {
        if (!StringUtils.hasText(flightNumber) || flightDate == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班号和日期不能为空");
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(flightDate);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date dayStart = calendar.getTime();

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date dayEnd = calendar.getTime();

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("flightNumber", flightNumber)
                .between("scheduledTime", dayStart, dayEnd)
                .eq("isDelete", 0);

        return this.getOne(queryWrapper);
    }
    /**
     * 获取需要检查延误的航班列表
     * @param currentTime 当前时间
     * @return 需要检查延误的航班列表
     */
    @Override
    public List<Flight> getFlightsNeedDelayCheck(Date currentTime) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentTime);
        calendar.add(Calendar.MINUTE, 30); // 30分钟后
        Date checkTime = calendar.getTime();

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.le("scheduledTime", checkTime)
                .ge("scheduledTime", currentTime)
                .eq("isDelete", 0)
                .orderByAsc("scheduledTime");

        return this.list(queryWrapper);
    }
    /**
     * 根据航班ID列表获取航班列表
     * @param flightIds 航班ID列表
     * @return 航班列表
     */
    @Override
    public List<Flight> getFlightsByIds(List<Long> flightIds) {
        if (CollectionUtils.isEmpty(flightIds)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "航班ID列表不能为空");
        }

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", flightIds)
                .eq("isDelete", 0)
                .orderByAsc("scheduledTime");

        return this.list(queryWrapper);
    }
    /**
     * 搜索航班
     * @param page 分页信息
     * @param flightNumber 航班号
     * @param airline 航空公司
     * @param airport 发生机场
     * @param route 航线
     * @param startTime 计划时间开始
     * @param endTime 计划时间结束
     * @return 航班列表
     */
    @Override
    public Page<Flight> searchFlights(Page<Flight> page, String flightNumber, String airline,
                                      String airport, String route, Date startTime, Date endTime) {
        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        if (StringUtils.hasText(flightNumber)) {
            queryWrapper.like("flightNumber", flightNumber);
        }
        if (StringUtils.hasText(airline)) {
            queryWrapper.like("airline", airline);
        }
        if (StringUtils.hasText(airport)) {
            queryWrapper.like("airport", airport);
        }
        if (StringUtils.hasText(route)) {
            queryWrapper.like("route", route);
        }
        if (startTime != null && endTime != null) {
            queryWrapper.between("scheduledTime", startTime, endTime);
        }

        queryWrapper.orderByAsc("scheduledTime");

        return this.page(page, queryWrapper);
    }
    /**
     * 更新航班的实际到达时间
     * @param flightId 航班ID
     * @param actualTime 实际到达时间
     * @return 是否更新成功
     */
    @Override
    public boolean updateActualTime(Long flightId, Date actualTime) {
        Flight flight = this.getById(flightId);
        if (flight == null || flight.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "航班不存在");
        }

        flight.setActualTime(actualTime);
        flight.setUpdateTime(new Date());

        // 自动计算延误时间
        if (actualTime != null && flight.getScheduledTime() != null) {
            long delayMs = actualTime.getTime() - flight.getScheduledTime().getTime();
            int delayMinutes = (int) (delayMs / (1000 * 60));
            flight.setDelayMinutes(Math.max(delayMinutes, 0));
        }

        return this.updateById(flight);
    }
    /**
     * 根据延误分钟数获取延误航班列表
     * @param minDelayMinutes 延误分钟数
     * @return 延误航班列表
     */
    @Override
    public List<Flight> getFlightsByDelayMinutes(Integer minDelayMinutes) {
        if (minDelayMinutes == null || minDelayMinutes < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "延误分钟数必须大于等于0");
        }

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("delayMinutes", minDelayMinutes)
                .eq("isDelete", 0)
                .orderByDesc("delayMinutes");

        return this.list(queryWrapper);
    }

    /**
     * 根据状态统计航班数量
     * @param status 航班状态
     * @return 航班数量
     */
    public long countByStatus(String status) {
        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", status)
                .eq("isDelete", 0);
        return this.count(queryWrapper);
    }

    /**
     * 获取最近更新的航班
     * @param hours 最近更新时间范围（小时）
     * @return 最近更新的航班列表
     */
    public List<Flight> getRecentlyUpdatedFlights(int hours) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.HOUR, -hours);
        Date sinceTime = calendar.getTime();

        QueryWrapper<Flight> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("updateTime", sinceTime)
                .eq("isDelete", 0)
                .orderByDesc("updateTime");

        return this.list(queryWrapper);
    }
}