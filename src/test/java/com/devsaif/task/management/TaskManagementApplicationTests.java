package com.devsaif.task.management;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@ConfigurationPropertiesScan
class TaskManagementApplicationTests {

	@Test
	void contextLoads() {
	}

}
