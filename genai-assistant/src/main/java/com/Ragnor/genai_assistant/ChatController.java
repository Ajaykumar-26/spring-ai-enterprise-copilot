package com.Ragnor.genai_assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder, SessionService sessionService) {
        this.chatClient = builder
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String question,
                      @RequestParam(defaultValue = "default-user") String sessionId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@RequestParam String message,
                                   @RequestParam String sessionId) {
        return chatClient.prompt()
                .system("You are a helpful Java and Spring AI tutor. Keep answers concise and accurate.")
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .stream()
                .content();
    }

    @GetMapping("/explain")
    public ConceptExplanation explain(@RequestParam String topic) {
        return chatClient.prompt()
                .system("""
                        You are a senior Java architect with 20+ years of experience.
                        Explain concepts accurately for a beginner who knows basic Java and MySQL.
                        Return a filled JSON object with actual values (do NOT return the JSON schema).
                        The codeExample field MUST contain actual Java code, not a description.
                        Keep summary under 2 sentences and difficultyLevel to Beginner, Intermediate, or Advanced.
                        """)
                .user(u -> u.text("Explain the Java concept: {topic}").param("topic", topic))
                .call()
                .entity(ConceptExplanation.class, spec -> spec
                        .useProviderStructuredOutput()
                        .validateSchema());
    }
}