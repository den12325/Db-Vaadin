package com.example.BuildingMaterials;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.vaadin.flow.component.page.AppShellConfigurator;
import jakarta.annotation.PostConstruct;
import java.security.Security;

@SpringBootApplication
public class BuildingMaterialsApplication implements AppShellConfigurator {

	static {
		System.setProperty("vaadin.productionMode", "true");
		System.setProperty("vaadin.servlet.productionMode", "true");
		System.setProperty("vaadin.disable.automatic.servlet.registration", "true");
		System.setProperty("java.net.preferIPv4Stack", "true");
		System.setProperty("java.awt.headless", "true");
	}

	@PostConstruct
	public void init() {
		Security.setProperty("networkaddress.cache.ttl", "0");
		Security.setProperty("networkaddress.cache.negative.ttl", "0");
	}

	public static void main(String[] args) {
		SpringApplication.run(BuildingMaterialsApplication.class, args);
		System.out.println("BuildingMaterials Application started successfully!");
	}
}
