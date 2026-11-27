package com.hutao.backend.framework.handler;

import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import com.hutao.backend.common.model.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器，把异常统一翻译成 {@link Result}。
 *
 * <p>为什么需要：没有它，异常会直接变成 500 堆栈返回给前端，格式和正常响应不一致；
 * 有了它，前端永远只处理一种响应结构。
 *
 * <p>处理顺序：业务异常 → 参数校验异常 → 兜底异常。
 *
 * <p>类比前端：相当于 React 的 ErrorBoundary，或 axios 拦截器里的统一错误处理。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@RestControllerAdvice  // Spring Web：全局 Controller 增强，配合 @ExceptionHandler 统一处理异常
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常：可预期错误，直接把码和消息返回给前端。
     *
     * @param e 业务异常
     * @return 失败响应
     */
    @ExceptionHandler(BusinessException.class)  // Spring Web：声明这个方法处理业务异常
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理 {@code @RequestBody + @Valid} 触发的校验失败。
     *
     * @param e 参数校验异常
     * @return 失败响应，code 为 1000
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)  // Spring Web：处理 @RequestBody + @Valid 的校验失败
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        return failOnValidation(e.getBindingResult());
    }

    /**
     * 处理查询参数对象（如 PageQuery）的校验失败。
     *
     * @param e 绑定异常
     * @return 失败响应，code 为 1000
     */
    @ExceptionHandler(BindException.class)  // Spring Web：处理查询参数对象（如 PageQuery）的校验失败
    public Result<Void> handleBindException(BindException e) {
        return failOnValidation(e.getBindingResult());
    }

    /**
     * 兜底处理未知异常：记录完整堆栈，只给前端兜底提示，避免泄露内部细节。
     *
     * @param e 未知异常
     * @return 失败响应，code 为 5000
     */
    @ExceptionHandler(Exception.class)  // Spring Web：兜底处理所有未被上面匹配的异常
    public Result<Void> handleException(Exception e) {
        log.error("未捕获的系统异常", e);
        return Result.fail(ErrorCode.SYSTEM_ERROR);
    }

    /**
     * 把字段校验错误拼成一条可读消息，方便前端定位是哪个参数错了。
     *
     * @param bindingResult 校验结果
     * @return 失败响应
     */
    private Result<Void> failOnValidation(BindingResult bindingResult) {
        String message = bindingResult.getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return Result.fail(ErrorCode.PARAM_ERROR.getCode(), message);
    }
}
