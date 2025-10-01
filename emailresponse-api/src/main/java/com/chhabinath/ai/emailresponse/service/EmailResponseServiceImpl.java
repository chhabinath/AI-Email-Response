package com.chhabinath.ai.emailresponse.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.chhabinath.ai.emailresponse.model.EmailRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class EmailResponseServiceImpl implements EmailGeneratorService {

	private final WebClient webClient;
	private final String apiKey;

	public EmailResponseServiceImpl(WebClient.Builder webClientBuilder, @Value("${gemini.api.key}") String geminiApiKey,
			@Value("${gemini.api.url}") String baseUrl) {
		this.webClient = webClientBuilder.baseUrl(baseUrl).build();
		this.apiKey = geminiApiKey;
	}

	@Override
	public String generateEmailReply(EmailRequest emailRequest) {

		// prompt building
		String prompt = buildPrompt(emailRequest);

		// prepare raw JSON body

		String requestBody = String.format("""
						{
				  "contents": [
				    {
				      "parts": [
				        {
				          "text": "%s"
				        }
				      ]
				    }
				  ]
				}""", prompt);

		// send request web client
		
		String response = webClient.post()
				.uri(uriBuilder -> uriBuilder
						.path("/v1beta/models/gemini-2.5-flash:generateContent")
						.build())
				.header("x-goog-api-key", apiKey)
				.header("Content-Type", "application/json")
				.bodyValue(requestBody)
				.retrieve()
				.bodyToMono(String.class)
				.block();
		
		//extract Response

		return extractResponseContext(response);
	}

	private String extractResponseContext(String response) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			JsonNode root = mapper.readTree(response);
			return root.path("candidates")
					.get(0)
					.path("content")
					.path("parts")
					.get(0)
					.path("text")
					.asText();
		} catch (JsonProcessingException e) {
			throw new RuntimeException(e);
		}
		
	}

	private String buildPrompt(EmailRequest emailRequest) {
		StringBuilder prompt = new StringBuilder();

		prompt.append("generate an profesional email reply for the following email");

		if (emailRequest.getTone() != null && !emailRequest.getTone().isEmpty()) {
			prompt.append("Use a").append(emailRequest.getTone()).append("tone.");
		}

		prompt.append("Orignal Email: \n").append(emailRequest.getEmailContent());
		return prompt.toString();
	}

}
