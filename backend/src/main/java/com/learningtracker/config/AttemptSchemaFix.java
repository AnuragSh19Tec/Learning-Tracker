package com.learningtracker.config;

import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AttemptSchemaFix {

	private final JdbcTemplate jdbcTemplate;

	public AttemptSchemaFix(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void dropUniqueDailyTask() {
		List<String> indexes = jdbcTemplate.query(
				"""
						SELECT DISTINCT INDEX_NAME
						FROM information_schema.statistics
						WHERE table_schema = DATABASE()
						  AND table_name = 'attempts'
						  AND column_name = 'daily_task_id'
						  AND NON_UNIQUE = 0
						  AND INDEX_NAME <> 'PRIMARY'
						""",
				(rs, rowNum) -> rs.getString(1));
		for (String index : indexes) {
			jdbcTemplate.execute("ALTER TABLE attempts DROP INDEX `" + index.replace("`", "") + "`");
		}
	}
}
