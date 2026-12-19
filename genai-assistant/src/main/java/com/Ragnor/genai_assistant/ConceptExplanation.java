package com.Ragnor.genai_assistant;

import java.util.List;

public record ConceptExplanation(
        String topic,
        String summary,
        String codeExample,
        List<String> keyPoints,
        String difficultyLevel
) {}