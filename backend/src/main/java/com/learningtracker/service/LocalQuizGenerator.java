package com.learningtracker.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;

@Service
public class LocalQuizGenerator implements IQuizGenerator {

	private static final Map<String, List<GeneratedQuestion>> BANK = Map.of(
			"inner join", List.of(
					question("What does an inner join keep?",
							"Only rows that match in both tables",
							"Every row from the left table",
							"Every row from the right table",
							"Every row from both tables",
							0,
							"An inner join returns only matching rows."),
					question("Which clause names the match columns?",
							"ON",
							"ORDER BY",
							"LIMIT",
							"DISTINCT",
							0,
							"The ON clause states how the tables match."),
					question("If a left row has no match, an inner join...",
							"drops that row",
							"keeps it with nulls",
							"duplicates it",
							"stops the query",
							0,
							"Unmatched rows are left out of an inner join."),
					question("Inner join is the right choice when you want...",
							"only related rows from both tables",
							"all left rows even without a match",
							"a sorted list of one table",
							"to delete unmatched rows",
							0,
							"Use an inner join for rows that exist on both sides.")),
			"left join", List.of(
					question("A left join keeps...",
							"every left row, with nulls when the right side has no match",
							"only matching rows",
							"every right row only",
							"no unmatched rows",
							0,
							"Left join preserves the left table."),
					question("When the right table has no match, the right columns are...",
							"NULL",
							"0",
							"empty strings always",
							"copied from the left table",
							0,
							"Missing right-side values appear as NULL."),
					question("LEFT JOIN is useful when you need...",
							"all left rows plus optional matches",
							"only rows that match on both sides",
							"to remove the left table",
							"a random sample",
							0,
							"Use a left join when the left rows must stay."),
					question("Which rows can a left join add beyond an inner join?",
							"Left rows with no right match",
							"Right rows with no left match",
							"Only duplicate matches",
							"Rows from a third table",
							0,
							"The extra rows are unmatched left rows.")),
			"right join", List.of(
					question("A right join keeps...",
							"every right row, with nulls when the left side has no match",
							"only matching rows",
							"every left row only",
							"no unmatched rows",
							0,
							"Right join preserves the right table."),
					question("When the left table has no match, the left columns are...",
							"NULL",
							"0",
							"copied from the right table",
							"removed from the result",
							0,
							"Missing left-side values appear as NULL."),
					question("RIGHT JOIN is the mirror of...",
							"LEFT JOIN",
							"INNER JOIN",
							"CROSS JOIN",
							"GROUP BY",
							0,
							"A right join keeps the right table the way a left join keeps the left table."),
					question("Which rows can a right join add beyond an inner join?",
							"Right rows with no left match",
							"Left rows with no right match",
							"Only sorted rows",
							"Deleted rows",
							0,
							"The extra rows are unmatched right rows.")),
			"full join", List.of(
					question("A full join keeps...",
							"matched rows plus unmatched rows from both tables",
							"only matched rows",
							"only left unmatched rows",
							"only right unmatched rows",
							0,
							"A full join keeps both sides."),
					question("If MySQL has no FULL JOIN, a common substitute is...",
							"LEFT JOIN UNION RIGHT JOIN",
							"only INNER JOIN",
							"ORDER BY",
							"DELETE",
							0,
							"Union of left and right joins can stand in for a full join."),
					question("Unmatched columns in a full join appear as...",
							"NULL",
							"0",
							"the other table's key",
							"FALSE",
							0,
							"The missing side is filled with NULL."),
					question("Use a full join when you need...",
							"every row from both tables",
							"only inner matches",
							"a single table scan",
							"to drop unmatched rows",
							0,
							"Full join is for seeing both matched and unmatched rows.")),
			"join with filters", List.of(
					question("A filter on the right table of a left join should often go...",
							"in the ON clause if unmatched left rows must stay",
							"only in ORDER BY",
							"in LIMIT",
							"after deleting the left table",
							0,
							"A WHERE filter on the right table can turn a left join into an inner join."),
					question("WHERE right.id IS NULL after a left join finds...",
							"left rows with no match",
							"every matched row",
							"right rows only",
							"duplicate keys",
							0,
							"That pattern lists unmatched left rows."),
					question("INNER JOIN with WHERE still returns...",
							"only rows that match and pass the filter",
							"every left row",
							"every right row",
							"unmatched rows from both sides",
							0,
							"The join still requires a match, then the filter applies."),
					question("Putting a right-table filter in WHERE on a left join can...",
							"drop unmatched left rows",
							"keep every left row",
							"create a full join",
							"ignore the ON clause",
							0,
							"WHERE on the right table removes NULL unmatched rows.")),
			"practice set", List.of(
					question("Which join keeps only matches?",
							"INNER JOIN",
							"LEFT JOIN",
							"RIGHT JOIN",
							"FULL JOIN",
							0,
							"Inner join keeps matching rows only."),
					question("Which join keeps every left row?",
							"LEFT JOIN",
							"INNER JOIN",
							"RIGHT JOIN",
							"CROSS JOIN",
							0,
							"Left join preserves the left table."),
					question("Unmatched columns are usually...",
							"NULL",
							"0",
							"FALSE",
							"the join key",
							0,
							"Missing joined values appear as NULL."),
					question("The match condition belongs in...",
							"ON",
							"LIMIT",
							"DISTINCT",
							"OFFSET",
							0,
							"ON names the columns that must match.")));

	@Override
	public List<GeneratedQuestion> generate(Aim aim, DailyTask task) {
		String key = task.getTopicTitle().toLowerCase(Locale.ROOT).trim();
		List<GeneratedQuestion> known = BANK.get(key);
		if (known != null) {
			return known;
		}
		return generic(task.getTopicTitle());
	}

	private List<GeneratedQuestion> generic(String topic) {
		List<GeneratedQuestion> questions = new ArrayList<>();
		questions.add(question(
				"What should you be able to explain after studying " + topic + "?",
				"The main idea and one example",
				"Only the title of the topic",
				"A list of unrelated tools",
				"Nothing until the aim ends",
				0,
				"A clear study note names the idea and an example."));
		questions.add(question(
				"A useful practice step for " + topic + " is...",
				"Work one small example and check the result",
				"Skip practice and mark the day done",
				"Copy a heading without reading it",
				"Change the aim title",
				0,
				"One checked example shows whether the topic is understood."));
		questions.add(question(
				"If a question about " + topic + " is wrong, you should...",
				"Read the reason and keep the missed idea for review",
				"Ignore it and advance anyway",
				"Delete the topic",
				"Close the aim",
				0,
				"Missed questions stay with the unfinished topic."));
		questions.add(question(
				"The daily task for " + topic + " fits the aim when it...",
				"stays within the daily minutes",
				"takes the whole weekend",
				"has no topic name",
				"skips the quiz",
				0,
				"Each topic is sized to the daily minutes."));
		return questions;
	}

	private static GeneratedQuestion question(
			String prompt,
			String a,
			String b,
			String c,
			String d,
			int correctIndex,
			String reason) {
		return new GeneratedQuestion(prompt, List.of(a, b, c, d), correctIndex, reason);
	}
}
