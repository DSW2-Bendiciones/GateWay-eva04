package com.example.Gateway_entrada;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayEntradaApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatewayEntradaApplication.class, args);
	}

}
