package com.learningtracker.api;

import java.time.LocalDate;

public record StudyDayResponse(LocalDate date, String topic, String outcome) {
}
