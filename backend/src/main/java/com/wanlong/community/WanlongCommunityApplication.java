package com.wanlong.community;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 万隆社区文化活动管理系统 - 启动类
 * 
 * @author Wanlong Community
 * @since 2025-12-25
 */
@SpringBootApplication
@MapperScan("com.wanlong.community.mapper")
public class WanlongCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(WanlongCommunityApplication.class, args);
        System.out.println("========================================");
        System.out.println("万隆社区文化活动管理系统启动成功！");
        System.out.println("接口文档地址: http://localhost:8080/swagger-ui.html");
        System.out.println("========================================");
    }
}
