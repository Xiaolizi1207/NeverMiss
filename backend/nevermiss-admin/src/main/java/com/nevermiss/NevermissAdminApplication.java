package com.nevermiss;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.nevermiss.model.mapper")
@EnableScheduling
public class NevermissAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(NevermissAdminApplication.class, args);

        // ========== 启动成功提示==========
        System.out.println("");
        System.out.println("========================================");
        System.out.println("    ✅ 后端服务启动完成！运行正常！");
        System.out.println("    🌐 端口：8080");
        System.out.println("    🚀 前端访问：http://localhost:5173");
        System.out.println("========================================");
        System.out.println("");
    }
}