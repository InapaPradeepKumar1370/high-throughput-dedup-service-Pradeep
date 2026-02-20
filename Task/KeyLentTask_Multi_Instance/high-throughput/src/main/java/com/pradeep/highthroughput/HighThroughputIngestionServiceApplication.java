package com.pradeep.highthroughput;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class HighThroughputIngestionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(HighThroughputIngestionServiceApplication.class, args);
		System.out.println("Application Started....................");
	}

}
