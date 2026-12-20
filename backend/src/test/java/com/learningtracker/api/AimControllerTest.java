package com.learningtracker.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class AimControllerTest {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void createPlanConfirmAndRejectSecondActiveAim() throws Exception {
		String token = registerAndLogin();
		String endDate = LocalDate.now().plusDays(14).toString();

		mockMvc.perform(post("/api/aims")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Learn SQL joins","endDate":"%s","dailyMinutes":20}
								""".formatted(endDate)))
				.andExpect(status().isUnauthorized());

		MvcResult created = mockMvc.perform(post("/api/aims")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Learn SQL joins","endDate":"%s","dailyMinutes":20}
								""".formatted(endDate)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("ACTIVE"))
				.andReturn();
		String aimId = objectMapper.readTree(created.getResponse().getContentAsString()).get("aimId").asText();

		mockMvc.perform(post("/api/aims")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Another aim","endDate":"%s","dailyMinutes":20}
								""".formatted(endDate)))
				.andExpect(status().isConflict());

		mockMvc.perform(post("/api/aims")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Learn SQL joins","endDate":"%s","dailyMinutes":5}
								""".formatted(LocalDate.now().toString())))
				.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/aims/" + aimId + "/plan")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topics[0].title").value("Inner join"));

		mockMvc.perform(post("/api/aims/" + aimId + "/plan/confirm")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"topics":[{"order":1,"title":"Inner join","minutes":20},{"order":2,"title":"Left join","minutes":20}]}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.planStatus").value("CONFIRMED"))
				.andExpect(jsonPath("$.today.topic").value("Inner join"))
				.andExpect(jsonPath("$.today.status").value("PENDING"));

		mockMvc.perform(get("/api/aims/active").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Learn SQL joins"));
	}

	private String registerAndLogin() throws Exception {
		String email = "aim-" + UUID.randomUUID() + "@test.com";
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Anurag","email":"%s","password":"Password123"}
								""".formatted(email)))
				.andExpect(status().isCreated());
		MvcResult login = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"Password123"}
								""".formatted(email)))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode body = objectMapper.readTree(login.getResponse().getContentAsString());
		return body.get("token").asText();
	}
}
