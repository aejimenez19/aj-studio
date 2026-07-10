package com.aejimenezdev.aureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class AurekaApplication {

	public static void main(String[] args) {
		SpringApplication.run(AurekaApplication.class, args);
	}

}
