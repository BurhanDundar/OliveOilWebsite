package com.zeytinova;

import org.springframework.boot.SpringApplication;

public class TestZeytinovaApplication {

	public static void main(String[] args) {
		SpringApplication.from(ZeytinovaApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
