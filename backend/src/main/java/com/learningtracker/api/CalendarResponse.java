package com.learningtracker.api;

import java.util.List;

public record CalendarResponse(List<StudyDayResponse> days) {
}
