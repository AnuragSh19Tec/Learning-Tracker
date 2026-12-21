package com.learningtracker.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.learningtracker.api.ActiveAimResponse;
import com.learningtracker.api.AimCreatedResponse;
import com.learningtracker.api.CreateAimRequest;
import com.learningtracker.api.PlanRequest;
import com.learningtracker.api.PlanResponse;
import com.learningtracker.api.TodayTaskResponse;
import com.learningtracker.api.TopicRequest;
import com.learningtracker.api.TopicResponse;
import com.learningtracker.api.UpdateAimRequest;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.PlanStatus;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.Topic;
import com.learningtracker.domain.User;
import com.learningtracker.repository.AimRepository;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.StudyPlanRepository;
import com.learningtracker.repository.TopicRepository;
import com.learningtracker.repository.UserRepository;

@Service
public class AimService {

	private final UserRepository userRepository;
	private final AimRepository aimRepository;
	private final StudyPlanRepository studyPlanRepository;
	private final TopicRepository topicRepository;
	private final DailyTaskRepository dailyTaskRepository;
	private final IPlanGenerator planGenerator;

	public AimService(
			UserRepository userRepository,
			AimRepository aimRepository,
			StudyPlanRepository studyPlanRepository,
			TopicRepository topicRepository,
			DailyTaskRepository dailyTaskRepository,
			IPlanGenerator planGenerator) {
		this.userRepository = userRepository;
		this.aimRepository = aimRepository;
		this.studyPlanRepository = studyPlanRepository;
		this.topicRepository = topicRepository;
		this.dailyTaskRepository = dailyTaskRepository;
		this.planGenerator = planGenerator;
	}

	@Transactional
	public AimCreatedResponse create(String email, CreateAimRequest request) {
		User user = requireUser(email);
		validateAim(request.endDate(), request.dailyMinutes());
		if (aimRepository.findByUserIdAndStatus(user.getId(), AimStatus.ACTIVE).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Archive the current aim before creating a new one");
		}
		Aim aim = aimRepository.save(new Aim(user.getId(), request.title().trim(), request.endDate(), request.dailyMinutes()));
		return new AimCreatedResponse(aim.getId(), aim.getStatus().name());
	}

	@Transactional(readOnly = true)
	public ActiveAimResponse active(String email) {
		User user = requireUser(email);
		Aim aim = aimRepository.findByUserIdAndStatus(user.getId(), AimStatus.ACTIVE)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No active aim"));
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId()).orElse(null);
		TodayTaskResponse today = dailyTaskRepository.findByAimIdAndStatus(aim.getId(), "PENDING")
				.or(() -> dailyTaskRepository.findFirstByAimIdAndStatusOrderByTaskDateDesc(aim.getId(), "DONE"))
				.map(task -> new TodayTaskResponse(task.getTopicTitle(), task.getTaskText(), task.getMinutes(), task.getStatus()))
				.orElse(null);
		return new ActiveAimResponse(
				aim.getId(),
				aim.getTitle(),
				aim.getEndDate(),
				aim.getDailyMinutes(),
				aim.getStatus().name(),
				plan == null ? null : plan.getStatus().name(),
				today);
	}

	@Transactional
	public ActiveAimResponse update(String email, java.util.UUID aimId, UpdateAimRequest request) {
		Aim aim = requireOwnedAim(email, aimId);
		requireActive(aim);
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId()).orElse(null);
		if (plan != null && plan.getStatus() == PlanStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The plan is already confirmed");
		}
		validateAim(request.endDate(), request.dailyMinutes());
		aim.update(request.endDate(), request.dailyMinutes());
		return active(email);
	}

	@Transactional
	public void archive(String email, java.util.UUID aimId) {
		Aim aim = requireOwnedAim(email, aimId);
		requireActive(aim);
		aim.archive();
	}

	@Transactional
	public PlanResponse generatePlan(String email, java.util.UUID aimId) {
		Aim aim = requireOwnedAim(email, aimId);
		requireActive(aim);
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId()).orElseGet(() -> studyPlanRepository.save(new StudyPlan(aim.getId())));
		if (plan.getStatus() == PlanStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The plan is already confirmed");
		}
		replaceTopics(plan, planGenerator.generate(aim).stream()
				.map(topic -> new TopicRequest(topic.order(), topic.title(), topic.minutes()))
				.toList());
		return toPlanResponse(plan);
	}

	@Transactional(readOnly = true)
	public PlanResponse getPlan(String email, java.util.UUID aimId) {
		Aim aim = requireOwnedAim(email, aimId);
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not generated yet"));
		return toPlanResponse(plan);
	}

	@Transactional
	public PlanResponse savePlan(String email, java.util.UUID aimId, PlanRequest request) {
		Aim aim = requireOwnedAim(email, aimId);
		requireActive(aim);
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not generated yet"));
		if (plan.getStatus() == PlanStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The plan is already confirmed");
		}
		validateTopics(request.topics(), aim.getDailyMinutes());
		replaceTopics(plan, request.topics());
		return toPlanResponse(plan);
	}

	@Transactional
	public ActiveAimResponse confirmPlan(String email, java.util.UUID aimId, PlanRequest request) {
		Aim aim = requireOwnedAim(email, aimId);
		requireActive(aim);
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not generated yet"));
		if (plan.getStatus() == PlanStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The plan is already confirmed");
		}
		if (request != null && request.topics() != null) {
			validateTopics(request.topics(), aim.getDailyMinutes());
			replaceTopics(plan, request.topics());
		}
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		if (topics.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The plan must contain at least one topic");
		}
		plan.confirm();
		Topic first = topics.get(0);
		dailyTaskRepository.save(new DailyTask(
				aim.getId(),
				first.getId(),
				LocalDate.now(),
				first.getTitle(),
				"Study " + first.getTitle() + " for " + first.getMinutes() + " minutes",
				first.getMinutes()));
		return active(email);
	}

	private void replaceTopics(StudyPlan plan, List<TopicRequest> topics) {
		topicRepository.deleteByPlanId(plan.getId());
		topicRepository.flush();
		for (TopicRequest topic : topics) {
			topicRepository.save(new Topic(plan.getId(), topic.order(), topic.title().trim(), topic.minutes()));
		}
	}

	private PlanResponse toPlanResponse(StudyPlan plan) {
		List<TopicResponse> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId()).stream()
				.map(topic -> new TopicResponse(
						topic.getId(),
						topic.getSortOrder(),
						topic.getTitle(),
						topic.getMinutes(),
						topic.getStatus().name()))
				.toList();
		return new PlanResponse(plan.getStatus().name(), topics);
	}

	private void validateAim(LocalDate endDate, int dailyMinutes) {
		if (!endDate.isAfter(LocalDate.now())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be after today");
		}
		if (dailyMinutes < 10 || dailyMinutes > 120) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Daily minutes must be between 10 and 120");
		}
	}

	private void validateTopics(List<TopicRequest> topics, int dailyMinutes) {
		if (topics == null || topics.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The plan must contain at least one topic");
		}
		for (TopicRequest topic : topics) {
			if (topic.minutes() > dailyMinutes) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each topic must fit the daily minutes");
			}
		}
	}

	private Aim requireOwnedAim(String email, java.util.UUID aimId) {
		User user = requireUser(email);
		return aimRepository.findByIdAndUserId(aimId, user.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aim not found"));
	}

	private void requireActive(Aim aim) {
		if (aim.getStatus() != AimStatus.ACTIVE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Aim is archived");
		}
	}

	private User requireUser(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required"));
	}
}
