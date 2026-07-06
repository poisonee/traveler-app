package com.traveler.service.feedback;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * 反馈服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.traveler.service", "com.traveler.common"},
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.traveler\\.common\\.redis\\..*"))
@MapperScan("com.traveler.service.feedback.mapper")
public class TravelerFeedbackServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelerFeedbackServiceApplication.class, args);
    }
}
