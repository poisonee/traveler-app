package com.traveler.common.core;

import java.lang.annotation.*;

/**
 * 缓存注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Cache {

    /**
     * 缓存键前缀
     */
    String key() default "";

    /**
     * 过期时间（秒）
     */
    long expire() default 3600;

    /**
     * 缓存类型
     */
    CacheType type() default CacheType.REDIS;

    /**
     * 是否缓存空值
     */
    boolean cacheNull() default false;
}