package com.nexcart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class NexcartApplication {

	public static void main(String[] args) {
		SpringApplication.run(NexcartApplication.class, args);
        System.out.println("\n APPLICATION STARTED SUCCESSFULLY!! 🎯");
	}

}
