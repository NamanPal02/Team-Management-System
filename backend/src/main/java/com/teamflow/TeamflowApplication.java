package com.teamflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TeamflowApplication {

	public static void main(String[] args) {

		System.out.println("DB_USERNAME: "
				+ System.getenv("DB_USERNAME"));

		System.out.println("DB_URL: "
				+ System.getenv("DB_URL"));

		System.out.println("DB_PASSWORD present: "
				+ (System.getenv("DB_PASSWORD") != null));

		System.out.println("JWT_SECRET present: "
				+ (System.getenv("JWT_SECRET") != null));

		SpringApplication.run(TeamflowApplication.class, args);
	}
}