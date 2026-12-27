package com.careershield;

import com.careershield.ai.AiSettings;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AiSettings.class)
public class CareerShieldApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerShieldApplication.class, args);
    }
}
