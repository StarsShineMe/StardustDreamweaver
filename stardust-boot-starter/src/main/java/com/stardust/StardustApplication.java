package com.stardust;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 星尘织梦学习平台 - 启动类
 */
@SpringBootApplication(scanBasePackages = "com.stardust")
@MapperScan({"com.stardust.modules.system.mapper", "com.stardust.modules.learning.mapper"})
public class StardustApplication {

    public static void main(String[] args) {
        SpringApplication.run(StardustApplication.class, args);
        System.out.println("  ____  _                  _           _   ");
        System.out.println(" / ___|| |_ __ _ _ __ __ _| |_   _ ___| |_ ");
        System.out.println(" \\___ \\| __/ _` | '__/ _` | | | | / __| __|");
        System.out.println("  ___) | || (_| | | | (_| | | |_| \\__ \\ |_ ");
        System.out.println(" |____/ \\__\\__,_|_|  \\__,_|_|\\__,_|___/\\__|");
        System.out.println("  星尘织梦学习平台启动成功！");
    }
}
