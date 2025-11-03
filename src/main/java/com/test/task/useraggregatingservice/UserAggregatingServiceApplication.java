package com.test.task.useraggregatingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class UserAggregatingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserAggregatingServiceApplication.class, args);
    }

}
