package com.traveler.common.core;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {

    // ========== 通用错误 1000-1999 ==========
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token失效"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    REPEATED_REQUEST(429, "重复请求，请稍后重试"),

    // ========== 用户模块 2000-2999 ==========
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_ALREADY_EXISTS(2002, "用户已存在"),
    PHONE_ALREADY_BIND(2003, "手机号已绑定"),
    PASSWORD_ERROR(2004, "密码错误"),
    VERIFY_CODE_ERROR(2005, "验证码错误"),
    VERIFY_CODE_EXPIRED(2006, "验证码已过期"),
    ACCOUNT_DISABLED(2007, "账号已被禁用"),
    USERNAME_EXISTS(2008, "用户名已存在"),
    AVATAR_UPLOAD_ERROR(2009, "头像上传失败"),

    // ========== 景区模块 3000-3999 ==========
    SCENIC_NOT_FOUND(3001, "景区不存在"),
    SCENIC_CLOSED(3002, "景区已关闭"),
    SCENIC_FULL(3003, "景区客流已满"),
    SCENIC_ALREADY_FAVORITE(3004, "已收藏该景区"),
    SCENIC_NOT_FAVORITE(3005, "未收藏该景区"),
    SCENIC_CREATE_ERROR(3006, "景区创建失败"),
    SCENIC_UPDATE_ERROR(3007, "景区更新失败"),
    SCENIC_DELETE_ERROR(3008, "景区删除失败"),

    // ========== 路线模块 4000-4999 ==========
    ROUTE_NOT_FOUND(4001, "路线不存在"),
    ROUTE_INVALID(4002, "路线数据无效"),
    ROUTE_CREATE_ERROR(4003, "路线创建失败"),
    ROUTE_UPDATE_ERROR(4004, "路线更新失败"),
    ROUTE_DELETE_ERROR(4005, "路线删除失败"),

    // ========== 社交模块 5000-5999 ==========
    POST_NOT_FOUND(5001, "动态不存在"),
    COMMENT_NOT_FOUND(5002, "评论不存在"),
    ALREADY_LIKED(5003, "已点赞"),
    NOT_LIKED_YET(5004, "未点赞无法取消"),
    POST_CREATE_ERROR(5005, "动态创建失败"),
    COMMENT_CREATE_ERROR(5006, "评论创建失败"),
    LIKE_CREATE_ERROR(5007, "点赞创建失败"),

    // ========== 互助模块 6000-6999 ==========
    HELP_NOT_FOUND(6001, "求助不存在"),
    HELP_ALREADY_SOLVED(6002, "求助已解决"),
    ANSWER_NOT_FOUND(6003, "回答不存在"),
    HELP_CREATE_ERROR(6004, "求助创建失败"),
    ANSWER_CREATE_ERROR(6005, "回答创建失败"),
    HELP_ALREADY_ANSWERED(6006, "已回答该求助"),

    // ========== 商家模块 7000-7999 ==========
    MERCHANT_NOT_FOUND(7001, "商家不存在"),
    MERCHANT_ALREADY_EXISTS(7002, "商家已入驻"),
    MERCHANT_DISABLED(7003, "商家已禁用"),
    PRODUCT_NOT_FOUND(7004, "商品不存在"),
    MERCHANT_CREATE_ERROR(7005, "商家创建失败"),
    MERCHANT_UPDATE_ERROR(7006, "商家更新失败"),

    // ========== 订单模块 8000-8999 ==========
    ORDER_NOT_FOUND(8001, "订单不存在"),
    ORDER_STATUS_ERROR(8002, "订单状态错误"),
    ORDER_ALREADY_PAID(8003, "订单已支付"),
    ORDER_CANCELLED(8004, "订单已取消"),
    ORDER_CREATE_ERROR(8005, "订单创建失败"),
    PAYMENT_ERROR(8006, "支付失败"),
    REFUND_ERROR(8007, "退款失败"),

    // ========== 文件模块 9000-9999 ==========
    FILE_UPLOAD_ERROR(9001, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORT(9002, "文件类型不支持"),
    FILE_SIZE_EXCEED(9003, "文件大小超出限制"),
    FILE_NOT_FOUND(9004, "文件不存在"),
    FILE_DELETE_ERROR(9005, "文件删除失败");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}