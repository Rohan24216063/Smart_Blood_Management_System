package com.LifeSaverBD.BMS;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories("com.LifeSaverBD.BMS.repository")
@EntityScan("com.LifeSaverBD.BMS.entity")
public class LifeSaverBdApplication {

	public static void main(String[] args) {
		SpringApplication.run(LifeSaverBdApplication.class, args);
	}

}
