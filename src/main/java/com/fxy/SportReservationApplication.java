package com.fxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SportReservationApplication {

    public static void main(String[] args) {
        SpringApplication.run(SportReservationApplication.class, args);
    }

}
