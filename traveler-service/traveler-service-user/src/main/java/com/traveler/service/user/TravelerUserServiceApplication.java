package com.traveler.service.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * 用户服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.traveler.service", "com.traveler.common"},
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.traveler\\.common\\.redis\\..*"))
@MapperScan("com.traveler.service.user.mapper")
public class TravelerUserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelerUserServiceApplication.class, args);
    }
}