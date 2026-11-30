package com.company.kzk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.company.kzk.common.mapper")
public class KzkApplication {
    public static void main(String[] args) {
        SpringApplication.run(KzkApplication.class, args);
    }
}
