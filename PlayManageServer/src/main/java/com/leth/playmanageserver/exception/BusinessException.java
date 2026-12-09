package com.leth.playmanageserver.exception;

import com.leth.playmanageserver.common.ResultCode;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, String detailMessage) {
        super(detailMessage);
        this.code = resultCode.getCode();
    }
}
