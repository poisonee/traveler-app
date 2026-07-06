package com.traveler.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@ComponentScan(basePackages = {"com.traveler.service", "com.traveler.common", "com.traveler.api"},
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.traveler\\.common\\.redis\\..*"))
@MapperScan({"com.traveler.service.user.mapper", "com.traveler.service.scenic.mapper",
        "com.traveler.service.route.mapper", "com.traveler.service.merchant.mapper",
        "com.traveler.service.social.mapper", "com.traveler.service.help.mapper",
        "com.traveler.service.feedback.mapper"})
public class TravelerApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(TravelerApiApplication.class, args);
    }
}
