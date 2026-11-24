package com.familytree;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class FamilyTreeApplication {

    public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(FamilyTreeApplication.class, args);

		// Initialize default admin user if needed
		// This is a simplified approach for development/testing only
    }
}