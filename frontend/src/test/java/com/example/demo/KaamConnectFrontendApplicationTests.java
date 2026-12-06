package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class KaamConnectFrontendApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void adminPostActionsRemainCsrfProtected() throws Exception {
		mockMvc.perform(post("/admin/workspace/profile"))
				.andExpect(status().isForbidden());
	}

	@Test
	void adminWorkspaceRendersAndIncludesCsrfForMutationForms()
			throws Exception {
		MockHttpSession adminSession = new MockHttpSession();
		adminSession.setAttribute("KC_AUTHENTICATED", true);
		adminSession.setAttribute("KC_ROLE", "ADMIN");
		adminSession.setAttribute("KC_JWT", "admin-test-token");
		adminSession.setAttribute("KC_FULL_NAME", "Admin Example");
		adminSession.setAttribute("KC_EMAIL", "admin@example.test");

		mockMvc.perform(get("/admin/dashboard")
						.param("tab", "categories")
						.session(adminSession))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/dashboard"))
				.andExpect(content().string(containsString("Create category")))
				.andExpect(content().string(not(containsString("Customer accounts"))))
				.andExpect(content().string(containsString("name=\"_csrf\"")));
	}

}
