package com.phasezero.catalog;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;


@SpringBootApplication
public class PhasezeroCatalogServiceApplication {

	public static void main(String[] args) {

		SpringApplication.run(PhasezeroCatalogServiceApplication.class, args);
	}

}
