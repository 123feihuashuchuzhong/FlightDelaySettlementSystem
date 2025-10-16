package com.airport.flightdelay.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.airport.flightdelay.model.entity.SystemConfig;
import com.airport.flightdelay.service.SystemConfigService;
import com.airport.flightdelay.mapper.SystemConfigMapper;
import org.springframework.stereotype.Service;

/**
* @author ASUS
* @description 针对表【system_config(系统配置表)】的数据库操作Service实现
* @createDate 2025-09-17 10:10:53
*/
@Service
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig>
    implements SystemConfigService{

}




