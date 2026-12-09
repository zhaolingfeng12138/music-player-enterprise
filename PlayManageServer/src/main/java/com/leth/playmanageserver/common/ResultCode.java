package com.leth.playmanageserver.common;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数校验失败"),
    UNAUTHORIZED(401, "未登录或令牌已失效"),
    FORBIDDEN(403, "无权限访问该资源"),
    NOT_FOUND(404, "目标资源不存在"),
    CONFLICT(409, "数据已存在或状态冲突"),
    UNSUPPORTED_MEDIA_TYPE(415, "不支持的文件类型"),
    INTERNAL_ERROR(500, "系统内部异常，请稍后重试");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
