package com.traveler.common.core;

/**
 * 缓存类型
 */
public enum CacheType {
    /** Redis缓存 */
    REDIS,
    /** 本地缓存 */
    LOCAL,
    /** 混合缓存 */
    HYBRID
}