package com.rulecollection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 规则收集应用启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.rulecollection")
public class RuleCollectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(RuleCollectionApplication.class, args);
    }

}