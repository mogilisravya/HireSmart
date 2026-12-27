package com.hiresmart;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
@SpringBootApplication(exclude = org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class)
@EnableAsync
public class HireSmartApplication {
    public static void main(String[] args) { SpringApplication.run(HireSmartApplication.class,args); }
}
