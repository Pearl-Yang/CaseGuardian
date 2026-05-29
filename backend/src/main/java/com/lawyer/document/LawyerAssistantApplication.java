package com.lawyer.document;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 检察院文书校验与管理系统 - 启动类
 */
@SpringBootApplication
@MapperScan("com.lawyer.document.mapper")
public class LawyerAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(LawyerAssistantApplication.class, args);
    }
}
