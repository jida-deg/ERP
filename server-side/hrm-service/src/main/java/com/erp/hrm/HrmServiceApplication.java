package com.erp.hrm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.erp.hrm.employee.account.config.KeycloakProperties;

@SpringBootApplication
@EnableConfigurationProperties(KeycloakProperties.class)
public class HrmServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(HrmServiceApplication.class, args);
		System.out.println("hello from HRM-service");
	}

}