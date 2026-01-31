package com.SimplifyMoneyServeice.SimplifyMoneyServeice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class SimplifyMoneyServeiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SimplifyMoneyServeiceApplication.class, args);
	}

}
