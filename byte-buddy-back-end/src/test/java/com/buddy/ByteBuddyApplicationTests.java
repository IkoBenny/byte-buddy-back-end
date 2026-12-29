package com.buddy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// The test does not talk to the database, so any address will do.
@SpringBootTest(properties = "spring.data.mongodb.uri=mongodb://localhost")
class ByteBuddyApplicationTests {

	@Test
	void contextLoads() {
	}

}
