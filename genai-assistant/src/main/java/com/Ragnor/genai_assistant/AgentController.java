package com.Ragnor.genai_assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final ChatClient chatClient;
    private final CompanyTools companyTools;

    public AgentController(ChatClient.Builder builder, CompanyTools companyTools) {
        this.chatClient = builder.build();
        this.companyTools = companyTools;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String question) {
        return chatClient.prompt()
                .system("You are a helpful Ragnor Corp assistant. Always use your tools when asked about dates, leave balances, or deployment windows.")
                .user(question)
                .tools(companyTools)
                .call()
                .content();
    }
}