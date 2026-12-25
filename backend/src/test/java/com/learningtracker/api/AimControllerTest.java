package com.learningtracker.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
	void createPlanConfirmAndAllowASecondActiveAim() throws Exception {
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
								{"title":"Learn DSA","endDate":"%s","dailyMinutes":20}
								""".formatted(endDate)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("ACTIVE"));

		mockMvc.perform(post("/api/aims")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Learn SQL joins","endDate":"%s","dailyMinutes":5}
								""".formatted(LocalDate.now().toString())))
				.andExpect(status().isBadRequest());

		MvcResult plan = mockMvc.perform(post("/api/aims/" + aimId + "/plan")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topics[0].title", containsString("Learn SQL joins")))
				.andExpect(jsonPath("$.topics[0].title", not("Inner join")))
				.andReturn();
		String firstTitle = objectMapper.readTree(plan.getResponse().getContentAsString()).get("topics").get(0).get("title").asText();

		mockMvc.perform(post("/api/aims/" + aimId + "/plan/confirm")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"topics":[{"order":1,"title":"%s","minutes":20},{"order":2,"title":"Left join","minutes":20}]}
								""".formatted(firstTitle)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.planStatus").value("CONFIRMED"))
				.andExpect(jsonPath("$.today.topic").value(firstTitle))
				.andExpect(jsonPath("$.today.status").value("PENDING"));

		mockMvc.perform(get("/api/aims").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void titleOnlyCreateUsesDefaultsAndArchivedGoalsStayOnTheList() throws Exception {
		String token = registerAndLogin();
		MvcResult created = mockMvc.perform(post("/api/aims")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Learn DSA\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		String aimId = objectMapper.readTree(created.getResponse().getContentAsString()).get("aimId").asText();

		mockMvc.perform(get("/api/aims").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Learn DSA"))
				.andExpect(jsonPath("$[0].dailyMinutes").value(20))
				.andExpect(jsonPath("$[0].endDate").value(LocalDate.now().plusDays(14).toString()));

		mockMvc.perform(post("/api/aims/" + aimId + "/archive").header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/aims").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].status").value("ARCHIVED"));
	}

	@Test
	void twoConfirmedGoalsKeepSeparateTodayTasks() throws Exception {
		String token = registerAndLogin();
		String endDate = LocalDate.now().plusDays(14).toString();
		String dsaId = createAndConfirm(token, "Learn DSA", endDate, "Arrays", "Strings");
		String speakingId = createAndConfirm(token, "Learn public speaking", endDate, "Breathing", "Openings");

		mockMvc.perform(get("/api/aims/" + dsaId + "/today").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topic").value("Arrays"))
				.andExpect(jsonPath("$.status").value("PENDING"));
		mockMvc.perform(get("/api/aims/" + speakingId + "/today").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topic").value("Breathing"))
				.andExpect(jsonPath("$.status").value("PENDING"));
	}

	private String createAndConfirm(String token, String title, String endDate, String first, String second) throws Exception {
		MvcResult created = mockMvc.perform(post("/api/aims")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"%s","endDate":"%s","dailyMinutes":20}
								""".formatted(title, endDate)))
				.andExpect(status().isCreated())
				.andReturn();
		String aimId = objectMapper.readTree(created.getResponse().getContentAsString()).get("aimId").asText();
		mockMvc.perform(post("/api/aims/" + aimId + "/plan").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/aims/" + aimId + "/plan/confirm")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"topics":[{"order":1,"title":"%s","minutes":20},{"order":2,"title":"%s","minutes":20}]}
								""".formatted(first, second)))
				.andExpect(status().isOk());
		return aimId;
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
