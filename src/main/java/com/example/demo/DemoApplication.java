package com.example.demo;
import java.security.Security;

import javax.annotation.PostConstruct;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "in.cdac.controller",
    "in.cdac.pojo",
    "in.cdac.service",
    "in.cdac.util",
    "in.cdac.Validator",
    "in.cdac.dto"
})
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
    @PostConstruct
    public void init() {
        Security.addProvider(new BouncyCastleProvider());
    }

}
