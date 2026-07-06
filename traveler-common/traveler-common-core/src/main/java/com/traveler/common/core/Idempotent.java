package com.traveler.common.core;

import java.lang.annotation.*;

/**
 * 幂等性注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 幂等键前缀
     */
    String key() default "";

    /**
     * 过期时间（毫秒）
     */
    long expire() default 3000;

    /**
     * 提示信息
     */
    String message() default "重复请求，请稍后重试";
}