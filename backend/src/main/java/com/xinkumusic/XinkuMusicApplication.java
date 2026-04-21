package com.xinkumusic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@MapperScan("com.xinkumusic.mapper")
public class XinkuMusicApplication {

    public static void main(String[] args) {
        SpringApplication.run(XinkuMusicApplication.class, args);
        System.out.println("======================================");
        System.out.println("    鑫酷音乐网站后端启动成功！");
        System.out.println("    访问地址：http://localhost:8080/api");
        System.out.println("======================================");
    }
}
