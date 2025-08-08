package com.madhusudhan.logmonitor.logmonitor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class LogmonitorApplicationTests {

	@Test
	void contextLoads() {
		// Test that the Spring Boot application context loads successfully
		// This ensures all beans are properly configured and there are no circular dependencies
	}

}
