package com.mines.waitless;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"app.admin.email=", "app.admin.password="})
class WaitlessApplicationTests {

	@Test
	void contextLoads() {
	}

}
