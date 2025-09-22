package com.example.sqlassignment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SqlassignmentApplicationTests {

	@Test
	void contextLoads() {
		// Test just ensures Spring context loads without making API calls
	}

}
