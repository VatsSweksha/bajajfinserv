// package com.example.bajaj_finserv_task;

// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication
// public class BajajFinservTaskApplication {

// 	public static void main(String[] args) {
// 		SpringApplication.run(BajajFinservTaskApplication.class, args);
// 	}

// }
package com.example.bajaj_finserv_task;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class BajajFinservTaskApplication {

	public static void main(String[] args) {
		SpringApplication.run(BajajFinservTaskApplication.class, args);
	}

	// Add this method
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}
