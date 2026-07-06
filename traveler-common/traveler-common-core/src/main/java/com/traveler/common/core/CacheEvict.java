package com.traveler.common.core;

import java.lang.annotation.*;

/**
 * 缓存清除注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheEvict {

    /**
     * 缓存键
     */
    String key() default "";

    /**
     * 是否清除所有缓存
     */
    boolean allEntries() default false;

    /**
     * 是否在方法执行前清除
     */
    boolean beforeInvocation() default false;
}