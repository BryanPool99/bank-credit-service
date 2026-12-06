package com.bank.credit;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifies that the credit application context starts successfully.
 */
@SpringBootTest(properties = {
		"spring.cloud.config.enabled=false",
		"spring.data.mongodb.auto-index-creation=false",
		"services.customer.url=http://localhost:8081/api/v1/customers"
})
class CreditServiceApplicationTests {

	/**
	 * Loads the application context and fails if bean configuration is invalid.
	 */
	@Test
	void contextLoads() {
	}

}
