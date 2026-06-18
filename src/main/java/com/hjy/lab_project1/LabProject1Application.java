// src/main/java/com/hjy/lab_project1/LabProject1Application.java
package com.hjy.lab_project1;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.hjy.lab_project1.mapper")
public class LabProject1Application {
    public static void main(String[] args) {
        SpringApplication.run(LabProject1Application.class, args);
    }
}