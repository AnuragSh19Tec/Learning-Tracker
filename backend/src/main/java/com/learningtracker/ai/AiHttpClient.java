package com.learningtracker.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.springframework.stereotype.Component;

@Component
public class AiHttpClient {

	private final HttpClient httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(15))
			.build();

	public String postJson(String url, String apiKeyHeader, String apiKey, String body) {
		try {
			HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
					.timeout(Duration.ofSeconds(120))
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(body));
			if (apiKeyHeader != null && apiKey != null && !apiKey.isBlank()) {
				builder.header(apiKeyHeader, apiKey);
			}
			HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				throw new IllegalStateException("AI request failed with status " + response.statusCode());
			}
			return response.body();
		} catch (IllegalStateException exception) {
			throw exception;
		} catch (Exception exception) {
			throw new IllegalStateException("AI request failed: " + exception.getMessage(), exception);
		}
	}
}
