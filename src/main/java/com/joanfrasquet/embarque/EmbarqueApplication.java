package com.joanfrasquet.embarque;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;
import java.time.ZoneId;

@SpringBootApplication
public class EmbarqueApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmbarqueApplication.class, args);
    }

    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("Europe/Madrid"));
    }
}
