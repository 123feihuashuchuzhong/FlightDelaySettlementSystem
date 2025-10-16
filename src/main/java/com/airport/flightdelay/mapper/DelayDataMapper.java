package com.airport.flightdelay.mapper;
import com.airport.flightdelay.model.entity.DelayData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DelayDataMapper extends BaseMapper<DelayData> {

    /**
     * 根据航班号和日期查询延误数据
     */
    @Select("SELECT * FROM delay_data WHERE flightNumber = #{flightNumber} " +
            "AND flightDate = #{flightDate} AND personType = #{personType} " +
            "AND isDelete = 0")
    DelayData findByFlightAndPersonType(@Param("flightNumber") String flightNumber,
                                        @Param("flightDate") LocalDate flightDate,
                                        @Param("personType") String personType);

    /**
     * 分页查询延误数据
     */
    IPage<DelayData> selectDelayDataPage(Page<DelayData> page, @Param("params") Map<String, Object> params);

    /**
     * 导出查询延误数据 - 修改为 Map 类型参数
     */
    List<DelayData> selectForExport(@Param("params") Map<String, Object> params);

    /**
     * 获取结算汇总统计
     */
    @Select("SELECT airline, serviceItem, personType, SUM(finalAmount) as totalAmount " +
            "FROM delay_data " +
            "WHERE settlementStatus = 'SETTLED' AND flightDate BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY airline, serviceItem, personType")
    List<Map<String, Object>> getSettlementSummary(@Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    /**
     * 按状态统计延误数据数量
     */
    @Select("SELECT status, COUNT(*) as count FROM delay_data " +
            "WHERE isDelete = 0 AND flightDate BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY status")
    List<Map<String, Object>> countByStatus(@Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    /**
     * 按航空公司统计金额
     */
    @Select("SELECT airline, SUM(finalAmount) as totalAmount FROM delay_data " +
            "WHERE isDelete = 0 AND flightDate BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY airline")
    List<Map<String, Object>> sumAmountByAirline(@Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);
}