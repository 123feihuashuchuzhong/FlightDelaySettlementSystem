package com.airport.flightdelay.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.airport.flightdelay.model.entity.OperationLog;
import com.airport.flightdelay.service.OperationLogService;
import com.airport.flightdelay.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

/**
* @author ASUS
* @description 针对表【operation_log(操作日志表)】的数据库操作Service实现
* @createDate 2025-09-17 10:10:12
*/
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog>
    implements OperationLogService{

}




