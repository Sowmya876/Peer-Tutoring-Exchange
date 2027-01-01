package com.example.peertutoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;

@SpringBootApplication(scanBasePackages = {"com.example.peertutoring", "edu.sst.peertutoringexchange"})
@EntityScan(basePackages = {"com.example.peertutoring", "edu.sst.peertutoringexchange"})
@EnableJpaRepositories(
        basePackages = {"com.example.peertutoring", "edu.sst.peertutoringexchange"},
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
public class PeerTutoringExchangeApplication {

	public static void main(String[] args) {
		SpringApplication.run(PeerTutoringExchangeApplication.class, args);
	}

}
