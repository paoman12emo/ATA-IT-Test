package com.example.ATA.IT;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAutoConfiguration
@SpringBootApplication
@EnableAsync
public class AtaItApplication {

	public static void main(String[] args) {
		SpringApplication.run(AtaItApplication.class, args);
	}

}
