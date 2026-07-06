package com.traveler.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 管理后台启动类
 */
@SpringBootApplication(scanBasePackages = "com.traveler")
public class TravelerAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelerAdminApplication.class, args);
    }
}