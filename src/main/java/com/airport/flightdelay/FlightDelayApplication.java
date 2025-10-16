package com.airport.flightdelay;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.airport.flightdelay.mapper")
@EnableAspectJAutoProxy
@EnableScheduling
@EnableCaching // 启用缓存功能
public class FlightDelayApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlightDelayApplication.class, args);
    }

}
