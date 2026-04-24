package org.example.ss14_3;

import org.example.ss14_3.service.FlashSaleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Ss143Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss143Application.class, args);
    }

    @Bean
    CommandLineRunner initData(FlashSaleService flashSaleService) {
        return args -> flashSaleService.initSampleData();
    }
}
