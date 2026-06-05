package com.fridgeai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fridgeai.mapper")
public class FridgeAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FridgeAiApplication.class, args);
    }
}
