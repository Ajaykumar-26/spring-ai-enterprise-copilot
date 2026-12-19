package com.Ragnor.genai_assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final ChatClient ragClient;

    public RagController(ChatClient.Builder builder, VectorStore vectorStore) {
        QuestionAnswerAdvisor qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .topK(2)
                        .similarityThreshold(0.5)
                        .build())
                .build();

        this.ragClient = builder
                .defaultAdvisors(qaAdvisor)
                .build();
    }

    public record RagAnswer(String answer, List<String> sources) {}

    @GetMapping("/ask")
    @SuppressWarnings("unchecked")
    public RagAnswer ask(@RequestParam String question) {
        ChatClientResponse response = ragClient.prompt()
                .user(question)
                .call()
                .chatClientResponse();

        String answer = response.chatResponse().getResult().getOutput().getText();

        List<Document> docs = (List<Document>) response.context()
                .getOrDefault(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS, List.of());

        List<String> sources = docs.stream()
                .map(doc -> doc.getMetadata().getOrDefault("source", "unknown").toString())
                .distinct()
                .toList();

        return new RagAnswer(answer, sources);
    }
    @GetMapping("/ask-filtered")
    @SuppressWarnings("unchecked")
    public RagAnswer askFiltered(@RequestParam String question,
                                 @RequestParam String department) {
        ChatClientResponse response = ragClient.prompt()
                .user(question)
                .advisors(a -> a.param(
                        QuestionAnswerAdvisor.FILTER_EXPRESSION,
                        "department == '" + department + "'"
                ))
                .call()
                .chatClientResponse();

        String answer = response.chatResponse().getResult().getOutput().getText();

        List<Document> docs = (List<Document>) response.context()
                .getOrDefault(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS, List.of());

        List<String> sources = docs.stream()
                .map(doc -> doc.getMetadata().getOrDefault("source", "unknown").toString())
                .distinct()
                .toList();

        return new RagAnswer(answer, sources);
    }

}