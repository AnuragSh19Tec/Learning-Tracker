package com.learningtracker.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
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
import com.learningtracker.domain.Question;
import com.learningtracker.repository.QuestionRepository;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private QuestionRepository questionRepository;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void completedDayProducesAShareableProgressLineAndConsoleReminder() throws Exception {
		String token = registerAndLogin();
		String aimId = startAim(token);

		mockMvc.perform(get("/api/aims/" + aimId + "/dashboard").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/aims/" + aimId + "/notifications").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.notifications[*].channel", hasItem("console")))
				.andExpect(jsonPath("$.notifications[*].type", hasItem("DAILY_STUDY_REMINDER")));

		String taskId = objectMapper.readTree(
				mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString())
				.get("taskId").asText();

		mockMvc.perform(post("/api/aims/" + aimId + "/today/session/finish").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(correctAnswers(taskId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.scorePercent").value(100));

		mockMvc.perform(post("/api/aims/" + aimId + "/today/note")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"An inner join keeps only the rows that match in both tables. I checked the ON clause with customer and order ids and saw unmatched rows drop out of the result."}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.decision").value("ADVANCE"));

		mockMvc.perform(get("/api/aims/" + aimId + "/progress-share").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topic").value("Inner join"))
				.andExpect(jsonPath("$.scorePercent").value(100))
				.andExpect(jsonPath("$.noteSentence").isNotEmpty())
				.andExpect(jsonPath("$.progressLine", containsString("Inner join, 100%,")))
				.andExpect(jsonPath("$.whatsappUrl", containsString("https://wa.me/?text=")));

		mockMvc.perform(get("/api/aims/" + aimId + "/notifications").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.notifications[*].type", hasItem("DAILY_PROGRESS_LINE_READY")));
	}

	private String correctAnswers(String taskId) {
		List<Question> questions = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(UUID.fromString(taskId));
		StringBuilder json = new StringBuilder("{\"answers\":[");
		for (int i = 0; i < questions.size(); i++) {
			Question question = questions.get(i);
			if (i > 0) {
				json.append(',');
			}
			json.append("{\"questionId\":\"").append(question.getId()).append("\",\"selectedIndex\":")
					.append(question.getCorrectIndex()).append(",\"flagged\":false}");
		}
		json.append("]}");
		return json.toString();
	}

	private String startAim(String token) throws Exception {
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
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/aims/" + aimId + "/plan/confirm")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"topics":[{"order":1,"title":"Inner join","minutes":20},{"order":2,"title":"Left join","minutes":20}]}
								"""))
				.andExpect(status().isOk());
		return aimId;
	}

	private String registerAndLogin() throws Exception {
		String email = "notify-" + UUID.randomUUID() + "@test.com";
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
