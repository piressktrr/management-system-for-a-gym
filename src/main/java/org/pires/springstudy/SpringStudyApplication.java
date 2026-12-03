package org.pires.springstudy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class SpringStudyApplication {

    public static void main(String[] args) {

        SpringApplication.run(SpringStudyApplication.class, args);
    }

}
