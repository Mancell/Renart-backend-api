package com.renartglobal.renart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.renartglobal")
public class RenartApplication {

	public static void main(String[] args) {
		SpringApplication.run(RenartApplication.class, args);
	}

}
