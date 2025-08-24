package com.zuo.town;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class TownApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(TownApplication.class, args);
    }

}
