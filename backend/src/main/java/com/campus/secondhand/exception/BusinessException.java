package com.campus.secondhand.exception;

import com.campus.secondhand.common.enums.ErrorMsg;
import lombok.Getter;

/**
 * 通用业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorMsg errorMsg;

    public BusinessException(ErrorMsg errorMsg) {
        super(errorMsg.getMsg());
        this.errorMsg = errorMsg;
    }

    public BusinessException(ErrorMsg errorMsg, String detailMessage) {
        super(detailMessage);
        this.errorMsg = errorMsg;
    }
}
