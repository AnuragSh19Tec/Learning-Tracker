package com.learningtracker.api;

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
class StudyControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private QuestionRepository questionRepository;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void passingScoreAndClearNoteAdvanceTheTopic() throws Exception {
		String token = registerAndLogin();
		String aimId = startAim(token);

		mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topic").value("Inner join"))
				.andExpect(jsonPath("$.status").value("PENDING"));

		mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz").header("Authorization", "Bearer " + token))
				.andExpect(status().isConflict());

		finishSession(token, aimId);

		MvcResult quiz = mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.submitted").value(false))
				.andExpect(jsonPath("$.questions.length()").value(4))
				.andExpect(jsonPath("$.questions[0].options.length()").value(4))
				.andExpect(jsonPath("$.questions[0].correctIndex").doesNotExist())
				.andReturn();
		String taskId = objectMapper.readTree(
				mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
						.andReturn()
						.getResponse()
						.getContentAsString())
				.get("taskId").asText();

		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(answersJson(taskId, true, false)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passed").value(true))
				.andExpect(jsonPath("$.results[0].correctOption").isNotEmpty())
				.andExpect(jsonPath("$.results[0].reason").isNotEmpty());

		mockMvc.perform(post("/api/aims/" + aimId + "/today/note")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"An inner join keeps only the rows that match in both tables. I checked the ON clause with customer and order ids and saw unmatched rows drop out of the result."}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result").value("CLEAR"))
				.andExpect(jsonPath("$.decision").value("ADVANCE"))
				.andExpect(jsonPath("$.nextTask.topic").value("Left join"));

		mockMvc.perform(get("/api/aims/" + aimId + "/today/progress")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.decision").value("ADVANCE"))
				.andExpect(jsonPath("$.progressLine").isNotEmpty());

		mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topic").value("Left join"))
				.andExpect(jsonPath("$.status").value("PENDING"));
	}

	@Test
	void failedQuizNeedsARetryBeforeNotesAndThenAPassAdvances() throws Exception {
		String token = registerAndLogin();
		String aimId = startAim(token);
		finishSession(token, aimId);
		String taskId = objectMapper.readTree(
				mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString())
				.get("taskId").asText();

		mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
		String firstQuestionId = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(UUID.fromString(taskId)).get(0).getId().toString();

		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(answersJson(taskId, false, false)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passed").value(false));

		mockMvc.perform(post("/api/aims/" + aimId + "/today/note")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"I studied inner join with two tables and wrote why unmatched rows disappear. The ON clause decides which customer and order rows stay together in the result."}
								"""))
				.andExpect(status().isConflict());

		MvcResult retry = mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz/retry")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.submitted").value(false))
				.andExpect(jsonPath("$.questions.length()").value(4))
				.andReturn();
		String retryQuestionId = objectMapper.readTree(retry.getResponse().getContentAsString()).get("questions").get(0).get("id").asText();
		org.junit.jupiter.api.Assertions.assertNotEquals(firstQuestionId, retryQuestionId);

		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(answersJson(taskId, true, false)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passed").value(true));

		mockMvc.perform(post("/api/aims/" + aimId + "/today/note")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"done"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result").value("VAGUE"))
				.andExpect(jsonPath("$.decision").value("ADVANCE"))
				.andExpect(jsonPath("$.nextTask.topic").value("Left join"));
	}

	@Test
	void flaggedQuestionsStayOutOfTheScoreAndNeedThreeValidAnswers() throws Exception {
		String token = registerAndLogin();
		String aimId = startAim(token);
		finishSession(token, aimId);
		String taskId = objectMapper.readTree(
				mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
						.andReturn()
						.getResponse()
						.getContentAsString())
				.get("taskId").asText();
		mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(answersJson(taskId, true, true)))
				.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(answersJson(taskId, true, false)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passed").value(true));

		mockMvc.perform(post("/api/aims/" + aimId + "/today/note")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"text\":\"\"}"))
				.andExpect(status().isBadRequest());
	}

	private String answersJson(String taskId, boolean correct, boolean flagTwo) throws Exception {
		List<Question> questions = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(UUID.fromString(taskId));
		StringBuilder json = new StringBuilder("{\"answers\":[");
		for (int i = 0; i < questions.size(); i++) {
			Question question = questions.get(i);
			boolean flagged = flagTwo && i >= 2;
			int selected = correct ? question.getCorrectIndex() : (question.getCorrectIndex() + 1) % 4;
			if (i > 0) {
				json.append(',');
			}
			json.append("{\"questionId\":\"").append(question.getId()).append("\",\"selectedIndex\":")
					.append(selected).append(",\"flagged\":").append(flagged).append('}');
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

	private void finishSession(String token, String aimId) throws Exception {
		mockMvc.perform(post("/api/aims/" + aimId + "/today/session/start").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/aims/" + aimId + "/today/session/finish").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sessionStatus").value("FINISHED"));
	}

	private String registerAndLogin() throws Exception {
		String email = "study-" + UUID.randomUUID() + "@test.com";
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
