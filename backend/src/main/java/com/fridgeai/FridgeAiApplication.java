package com.fridgeai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@MapperScan("com.fridgeai.mapper")
@EnableRetry
public class FridgeAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FridgeAiApplication.class, args);
    }
}
