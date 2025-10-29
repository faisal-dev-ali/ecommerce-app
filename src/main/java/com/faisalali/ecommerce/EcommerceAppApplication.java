package com.faisalali.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EcommerceAppApplication {

	static void main(String[] args) {
		SpringApplication.run(EcommerceAppApplication.class, args);
	}

}
