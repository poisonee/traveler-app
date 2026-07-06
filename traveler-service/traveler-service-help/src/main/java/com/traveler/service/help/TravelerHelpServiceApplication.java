package com.traveler.service.help;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * 互助服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.traveler.service", "com.traveler.common"},
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.traveler\\.common\\.redis\\..*"))
@MapperScan("com.traveler.service.help.mapper")
public class TravelerHelpServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelerHelpServiceApplication.class, args);
    }
}
