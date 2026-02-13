package com.rental.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class RentalMarketplaceServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(RentalMarketplaceServiceApplication.class, args);
	}

}
