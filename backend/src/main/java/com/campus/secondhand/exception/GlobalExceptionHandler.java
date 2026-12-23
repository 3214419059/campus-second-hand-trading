package com.campus.secondhand.exception;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultVo<?> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        Map<String, String> collect = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        err -> err.getDefaultMessage() != null ? err.getDefaultMessage() : "参数不合法",
                        (first, second) -> first
                ));
        String firstMsg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(msg -> msg != null && !msg.isBlank())
                .findFirst()
                .orElse(ErrorMsg.PARAM_ERROR.getMsg());
        return new ResultVo<>(0, firstMsg, collect);
    }

    @ExceptionHandler(BindException.class)
    public ResultVo<?> handleBindException(BindException e) {
        Map<String, String> collect = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        err -> err.getDefaultMessage() != null ? err.getDefaultMessage() : "参数不合法",
                        (first, second) -> first
                ));
        String firstMsg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(msg -> msg != null && !msg.isBlank())
                .findFirst()
                .orElse(ErrorMsg.PARAM_ERROR.getMsg());
        return new ResultVo<>(0, firstMsg, collect);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResultVo<?> handleHttpMessageNotReadable() {
        return ResultVo.fail(ErrorMsg.MISSING_PARAMETER, "请求体格式错误");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResultVo<?> handleMissingServletRequestParameter(MissingServletRequestParameterException e) {
        return ResultVo.fail(ErrorMsg.MISSING_PARAMETER, "缺少参数: " + e.getParameterName());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResultVo<?> handleConstraintViolation(ConstraintViolationException e) {
        Set<ConstraintViolation<?>> set = e.getConstraintViolations();
        Map<String, String> map = new HashMap<>();
        for (ConstraintViolation<?> cv : set) {
            String[] param = cv.getPropertyPath().toString().split("\\.");
            map.put(param[param.length - 1], cv.getMessage());
        }
        return ResultVo.fail(ErrorMsg.PARAM_ERROR, map);
    }

    @ExceptionHandler(BusinessException.class)
    public ResultVo<?> handleBusinessException(BusinessException e) {
        return new ResultVo<>(0, e.getMessage(), null);
    }

    @ExceptionHandler(ParamException.class)
    public ResultVo<?> handleParamException(ParamException e) {
        return ResultVo.fail(ErrorMsg.PARAM_ERROR, e.getMap());
    }

    @ExceptionHandler(MissingRequestCookieException.class)
    public ResultVo<?> handleMissingRequestCookie() {
        return ResultVo.fail(ErrorMsg.COOKIE_ERROR);
    }
}
