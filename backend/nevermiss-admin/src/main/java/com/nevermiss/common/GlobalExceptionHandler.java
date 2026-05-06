package com.nevermiss.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


/**@RestControllerAdvice = @ControllerAdvice + @ResponseBody
 * @ControllerAdvice： 对所有 Controller 进行统一增强，添加全局的异常处理逻辑，用人话说就是在controller 层进行统一处理，比如统一处理异常，统一返回格式等等。
 * @ResponseBody： 将返回值转为 JSON
 */
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(BusinessException.class) // 处理业务异常，一句话总结，当发生某种异常时，执行这个方法，
    public Result handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }
    // 保底异常
    @ExceptionHandler(Exception.class)
    public Result handleOther(Exception e) {
        return Result.error("服务器异常：" + e.getMessage());
    }

}
