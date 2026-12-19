package com.Ragnor.genai_assistant;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class RagConfig {

    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();

        List<Document> docs = List.of(
                new Document(
                        "Ragnor Corp employees receive 26 days of paid leave per calendar year. Up to 8 unused days carry over to the next year.",
                        Map.of("department", "HR", "source", "leave-policy.txt")
                ),
                new Document(
                        "Remote work policy: Employees may work remotely up to 3 days per week. Tuesdays and Thursdays are mandatory in-office days.",
                        Map.of("department", "HR", "source", "remote-policy.txt")
                ),
                new Document(
                        "Production deployments are allowed only Monday through Thursday between 10:00 AM and 4:00 PM IST. Friday deployments require VP approval.",
                        Map.of("department", "Engineering", "source", "deploy-policy.txt")
                ),
                new Document(
                        "Expenses under Rs. 5,000 can be reimbursed automatically with a receipt. Anything above Rs. 5,000 requires manager approval.",
                        Map.of("department", "Finance", "source", "expense-policy.txt")
                )
        );

        // SimpleVectorStore uses add() — note that production stores like PGVector/Qdrant also support upsert()
        store.add(docs);
        return store;
    }
}