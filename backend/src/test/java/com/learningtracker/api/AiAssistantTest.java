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
import com.learningtracker.ai.IAIService;

@SpringBootTest
@AutoConfigureMockMvc
class AiAssistantTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private IAIService aiService;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void planQuizAndNoteReviewGoThroughTheBackendAiInterface() throws Exception {
		org.junit.jupiter.api.Assertions.assertEquals("local", aiService.provider());

		String token = registerAndLogin();
		String endDate = LocalDate.now().plusDays(14).toString();
		MvcResult created = mockMvc.perform(post("/api/aims")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Learn SQL joins","endDate":"%s","dailyMinutes":20}
								""".formatted(endDate)))
				.andExpect(status().isCreated())
				.andReturn();
		String aimId = objectMapper.readTree(created.getResponse().getContentAsString()).get("aimId").asText();

		mockMvc.perform(post("/api/aims/" + aimId + "/plan").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topics[0].title").value(org.hamcrest.Matchers.containsString("Learn SQL joins")))
				.andExpect(jsonPath("$.topics.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

		mockMvc.perform(post("/api/aims/" + aimId + "/plan/confirm")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"topics":[{"order":1,"title":"Inner join","minutes":20},{"order":2,"title":"Left join","minutes":20}]}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/aims/" + aimId + "/today/session/finish").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.questions.length()").value(4))
				.andExpect(jsonPath("$.questions[0].options.length()").value(4))
				.andExpect(jsonPath("$.questions[0].correctIndex").doesNotExist());

		String taskId = objectMapper.readTree(
				mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
						.andReturn()
						.getResponse()
						.getContentAsString())
				.get("taskId").asText();
		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(correctAnswers(token, aimId, taskId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passed").value(true));

		mockMvc.perform(post("/api/aims/" + aimId + "/today/note")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"An inner join keeps only the rows that match in both tables. I checked the ON clause with customer and order ids and saw unmatched rows drop out of the result."}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result").value("CLEAR"))
				.andExpect(jsonPath("$.decision").value("ADVANCE"));
	}

	private String correctAnswers(String token, String aimId, String taskId) throws Exception {
		MvcResult quiz = mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode questions = objectMapper.readTree(quiz.getResponse().getContentAsString()).get("questions");
		StringBuilder json = new StringBuilder("{\"answers\":[");
		for (int i = 0; i < questions.size(); i++) {
			if (i > 0) {
				json.append(',');
			}
			json.append("{\"questionId\":\"").append(questions.get(i).get("id").asText())
					.append("\",\"selectedIndex\":0,\"flagged\":false}");
		}
		json.append("]}");
		return json.toString();
	}

	private String registerAndLogin() throws Exception {
		String email = "ai-" + UUID.randomUUID() + "@test.com";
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
		return objectMapper.readTree(login.getResponse().getContentAsString()).get("token").asText();
	}
}
