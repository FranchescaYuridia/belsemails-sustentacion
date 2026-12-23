package com.belsemerch.mailing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "BELSE_CONTEXT_TEST", matches = "true")
class MailingBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
