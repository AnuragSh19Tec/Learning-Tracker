package com.learningtracker.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learningtracker.api.PlanResponse;
import com.learningtracker.api.RemainingPlanRequest;
import com.learningtracker.api.SplitTopicRequest;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.Topic;
import com.learningtracker.domain.TopicStatus;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.TopicRepository;

@Service
public class PlanService {

	private final AimAccess aimAccess;
	private final AimService aimService;
	private final TopicRepository topicRepository;
	private final StudySupport studySupport;

	public PlanService(
			AimAccess aimAccess,
			AimService aimService,
			TopicRepository topicRepository,
			StudySupport studySupport) {
		this.aimAccess = aimAccess;
		this.aimService = aimService;
		this.topicRepository = topicRepository;
		this.studySupport = studySupport;
	}

	@Transactional
	public PlanResponse remaining(String email, UUID aimId, RemainingPlanRequest request) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		StudyPlan plan = aimAccess.requireConfirmedPlan(aim.getId());
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		List<Topic> remaining = topics.stream().filter(topic -> topic.getStatus() == TopicStatus.REMAINING).toList();
		Set<UUID> remainingIds = new HashSet<>();
		remaining.forEach(topic -> remainingIds.add(topic.getId()));
		DailyTask pending = studySupport.pendingTask(aim.getId());
		StudyRules.requireRemainingReorder(
				remainingIds,
				request.topicIds(),
				pending == null ? null : pending.getTopicId());
		int order = 1;
		for (Topic topic : topics) {
			if (topic.getStatus() == TopicStatus.ADVANCED) {
				topic.replace(order++, topic.getTitle(), topic.getMinutes());
			}
		}
		for (UUID topicId : request.topicIds()) {
			Topic topic = remaining.stream().filter(item -> item.getId().equals(topicId)).findFirst().orElseThrow();
			topic.replace(order++, topic.getTitle(), topic.getMinutes());
		}
		return aimService.toPlanResponse(plan);
	}

	@Transactional
	public PlanResponse split(String email, UUID aimId, UUID topicId, SplitTopicRequest request) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		StudyPlan plan = aimAccess.requireConfirmedPlan(aim.getId());
		Topic topic = topicRepository.findByIdAndPlanId(topicId, plan.getId())
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "Topic not found"));
		StudyRules.requireSplit(
				topic.getStatus() == TopicStatus.REMAINING,
				request.topics().size(),
				request.topics().stream().map(SplitTopicRequest.SplitPartRequest::minutes).toList(),
				aim.getDailyMinutes());
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		int insertAt = topic.getSortOrder();
		int extra = request.topics().size() - 1;
		for (int i = topics.size() - 1; i >= 0; i--) {
			Topic current = topics.get(i);
			if (current.getSortOrder() > insertAt) {
				current.replace(current.getSortOrder() + extra, current.getTitle(), current.getMinutes());
			}
		}
		SplitTopicRequest.SplitPartRequest first = request.topics().get(0);
		topic.replace(insertAt, first.title().trim(), first.minutes());
		for (int i = 1; i < request.topics().size(); i++) {
			SplitTopicRequest.SplitPartRequest part = request.topics().get(i);
			topicRepository.save(new Topic(plan.getId(), insertAt + i, part.title().trim(), part.minutes()));
		}
		DailyTask pending = studySupport.pendingTask(aim.getId());
		if (pending != null && pending.getTopicId().equals(topic.getId())) {
			pending.replaceTopic(
					topic.getId(),
					topic.getTitle(),
					pending.isRepeatDay()
							? "Review " + topic.getTitle() + " for " + pending.getMinutes() + " minutes"
							: "Study " + topic.getTitle() + " for " + topic.getMinutes() + " minutes",
					pending.isRepeatDay() ? pending.getMinutes() : topic.getMinutes());
		}
		return aimService.toPlanResponse(plan);
	}
}
