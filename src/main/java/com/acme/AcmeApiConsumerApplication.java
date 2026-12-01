package com.acme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AcmeApiConsumerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AcmeApiConsumerApplication.class, args);
	}

}
