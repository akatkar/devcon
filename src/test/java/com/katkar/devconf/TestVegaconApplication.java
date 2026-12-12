package com.katkar.devconf;

import org.springframework.boot.SpringApplication;

public class TestVegaconApplication {

	public static void main(String[] args) {
		SpringApplication.from(DevconfApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
