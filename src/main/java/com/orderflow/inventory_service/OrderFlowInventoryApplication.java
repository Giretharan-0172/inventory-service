package com.orderflow.inventory_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableAsync
@EnableRetry
public class OrderFlowInventoryApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderFlowInventoryApplication.class, args);
	}

}
