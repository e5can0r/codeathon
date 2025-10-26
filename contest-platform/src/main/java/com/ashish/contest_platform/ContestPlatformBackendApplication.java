package com.ashish.contest_platform;

import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableAsync
public class ContestPlatformBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ContestPlatformBackendApplication.class, args);
	}

}
