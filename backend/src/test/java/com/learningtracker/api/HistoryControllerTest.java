package com.learningtracker.api;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class HistoryControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private QuestionRepository questionRepository;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void seededWeekShowsHistoryCalendarAndKeepsPastDaysAfterPlanEdits() throws Exception {
		String token = registerAndLogin();
		MvcResult seeded = mockMvc.perform(post("/api/aims/worked-week")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Learn SQL joins"))
				.andExpect(jsonPath("$.today.topic").value("Practice set"))
				.andReturn();
		String aimId = objectMapper.readTree(seeded.getResponse().getContentAsString()).get("aimId").asText();

		mockMvc.perform(get("/api/aims/" + aimId + "/dashboard").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.history.length()").value(7))
				.andExpect(jsonPath("$.history[0].topic").value("Inner join"))
				.andExpect(jsonPath("$.history[0].outcome").value("ADVANCED"))
				.andExpect(jsonPath("$.history[2].outcome").value("REPEATED"))
				.andExpect(jsonPath("$.history[3].outcome").value("MISSED"))
				.andExpect(jsonPath("$.history[4].topic").value("Right join"))
				.andExpect(jsonPath("$.history[4].outcome").value("ADVANCED"))
				.andExpect(jsonPath("$.today.topic").value("Practice set"))
				.andExpect(jsonPath("$.today.status").value("PENDING"));

		mockMvc.perform(get("/api/aims/" + aimId + "/calendar").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.days.length()").value(7))
				.andExpect(jsonPath("$.days[6].topic").value("Join with filters"))
				.andExpect(jsonPath("$.days[6].outcome").value("ADVANCED"));

		MvcResult plan = mockMvc.perform(get("/api/aims/" + aimId + "/plan")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode topics = objectMapper.readTree(plan.getResponse().getContentAsString()).get("topics");
		String practiceId = topics.get(5).get("id").asText();
		String mistakesId = topics.get(6).get("id").asText();
		String timedId = topics.get(7).get("id").asText();

		mockMvc.perform(put("/api/aims/" + aimId + "/plan/remaining")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"topicIds":["%s","%s","%s"]}
								""".formatted(practiceId, timedId, mistakesId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topics[5].title").value("Practice set"))
				.andExpect(jsonPath("$.topics[6].title").value("Timed practice"))
				.andExpect(jsonPath("$.topics[7].title").value("Common join mistakes"));

		mockMvc.perform(post("/api/aims/" + aimId + "/plan/topics/" + timedId + "/split")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"topics":[{"title":"Timed practice A","minutes":10},{"title":"Timed practice B","minutes":10}]}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topics[6].title").value("Timed practice A"))
				.andExpect(jsonPath("$.topics[7].title").value("Timed practice B"));

		mockMvc.perform(get("/api/aims/" + aimId + "/calendar").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.days.length()").value(7))
				.andExpect(jsonPath("$.days[0].topic").value("Inner join"))
				.andExpect(jsonPath("$.days[2].outcome").value("REPEATED"));
	}

	@Test
	void repeatDayShowsTheQuestionsMissedLastTime() throws Exception {
		String token = registerAndLogin();
		MvcResult seeded = mockMvc.perform(post("/api/aims/worked-week")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andReturn();
		String aimId = objectMapper.readTree(seeded.getResponse().getContentAsString()).get("aimId").asText();
		String taskId = objectMapper.readTree(
				mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString())
				.get("taskId").asText();

		mockMvc.perform(get("/api/aims/" + aimId + "/today/quiz").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/aims/" + aimId + "/today/quiz")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(wrongAnswers(taskId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passed").value(false));

		mockMvc.perform(post("/api/aims/" + aimId + "/today/note")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"The practice set mixed inner and left joins. I missed which rows stay when the right table has no match, so I need another short review of those questions."}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.decision").value("REPEAT"));

		mockMvc.perform(get("/api/aims/" + aimId + "/today").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.repeatDay").value(true))
				.andExpect(jsonPath("$.topic").value("Practice set"))
				.andExpect(jsonPath("$.missedQuestions.length()").value(4))
				.andExpect(jsonPath("$.missedQuestions[*].prompt", hasItem("Which join keeps only matches?")));
	}

	private String wrongAnswers(String taskId) {
		List<Question> questions = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(UUID.fromString(taskId));
		StringBuilder json = new StringBuilder("{\"answers\":[");
		for (int i = 0; i < questions.size(); i++) {
			Question question = questions.get(i);
			int selected = (question.getCorrectIndex() + 1) % 4;
			if (i > 0) {
				json.append(',');
			}
			json.append("{\"questionId\":\"").append(question.getId()).append("\",\"selectedIndex\":")
					.append(selected).append(",\"flagged\":false}");
		}
		json.append("]}");
		return json.toString();
	}

	private String registerAndLogin() throws Exception {
		String email = "history-" + UUID.randomUUID() + "@test.com";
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
