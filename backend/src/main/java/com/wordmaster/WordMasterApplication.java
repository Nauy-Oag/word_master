package com.wordmaster;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能背单词系统 - 主启动类
 */
@SpringBootApplication
@MapperScan("com.wordmaster.mapper")
public class WordMasterApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(WordMasterApplication.class, args);
    }
}

