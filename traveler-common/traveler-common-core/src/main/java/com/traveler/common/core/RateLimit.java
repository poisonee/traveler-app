package com.traveler.common.core;

import java.lang.annotation.*;

/**
 * 限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * 限流键
     */
    String key() default "";

    /**
     * 令牌数量
     */
    long value() default 100;

    /**
     * 时间窗口（秒）
     */
    long window() default 1;

    /**
     * 提示信息
     */
    String message() default "请求过于频繁，请稍后重试";
}