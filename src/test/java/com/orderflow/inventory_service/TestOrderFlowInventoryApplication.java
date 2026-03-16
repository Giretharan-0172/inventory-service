package com.orderflow.inventory_service;

import org.springframework.boot.SpringApplication;

public class TestOrderFlowInventoryApplication {

	public static void main(String[] args) {
		SpringApplication.from(OrderFlowInventoryApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
