package com.traveler.service.merchant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * 商家服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.traveler.service", "com.traveler.common"},
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.traveler\\.common\\.redis\\..*"))
@MapperScan("com.traveler.service.merchant.mapper")
public class TravelerMerchantServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelerMerchantServiceApplication.class, args);
    }
}
