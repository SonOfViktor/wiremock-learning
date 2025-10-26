package by.aston.laba.wiremock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WiremockLearningApplication {

	public static void main(String[] args) {
		SpringApplication.run(WiremockLearningApplication.class, args);
	}

}
