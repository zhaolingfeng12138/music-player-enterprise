package com.leth.playmanageserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.leth.playmanageserver.mapper")
public class PlayManageServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(PlayManageServerApplication.class, args);
    }
}
