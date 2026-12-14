package com.katkar.devcon;

import org.springframework.boot.SpringApplication;

public class TestVegaconApplication {

	public static void main(String[] args) {
		SpringApplication.from(DevConApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
