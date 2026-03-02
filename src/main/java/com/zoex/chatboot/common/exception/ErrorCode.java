package com.zoex.chatboot.common.exception;

public enum ErrorCode {

    PARAM_ERROR(4001, "参数错误"),
    NOT_LOGIN(4002, "未登录或登录失效"),
    NO_PERMISSION(4003, "无权限"),
    ACCOUNT_OR_PASSWORD_ERROR(4005, "账号或密码错误"),
    TOKEN_QUOTA_NOT_ENOUGH(4101, "Token额度不足"),
    TOO_MANY_REQUESTS(4209, "请求过于频繁"),
    SYSTEM_ERROR(5000, "系统异常");

    private final int code;
    private final String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
