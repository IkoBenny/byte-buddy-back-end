package com.buddy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// The tests do not talk to the database, so any address will do.
@SpringBootTest(properties = "spring.data.mongodb.uri=mongodb://localhost")
@AutoConfigureMockMvc
class ByteBuddyApplicationTests {
	@Autowired
	private MockMvc mvc;

	@Test
	void contextLoads() {
	}

	@Test
	void otherWebsitesCannotSaveNotes() throws Exception {
		for (String path : new String[] { "/players", "/teams", "/games", "/coaches" }) {
			// Browsers ask permission like this before sending JSON to another site.
			mvc.perform(options(path).header("Origin", "https://example.com")
					.header("Access-Control-Request-Method", "POST")
					.header("Access-Control-Request-Headers", "content-type"))
					.andExpect(status().isForbidden())
					.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
			// Plain text is sent without asking, so it must not be accepted.
			mvc.perform(post(path).header("Origin", "https://example.com")
					.contentType(MediaType.TEXT_PLAIN).content("{}"))
					.andExpect(status().isUnsupportedMediaType());
		}
	}
}
