package com.nevermiss.controller;


import com.nevermiss.common.BusinessException;
import com.nevermiss.common.enums.ErrorCodeEnum;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//测试类
@RestController
public class TestController {
    @GetMapping("/test")
    public String test() {
        throw new BusinessException(ErrorCodeEnum.USER_NOT_FOUND.getCode(), "测试异常");
    }
}
