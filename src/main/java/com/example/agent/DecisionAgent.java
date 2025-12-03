package com.example.agent;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Function;

@Component
public class DecisionAgent implements Agent {
    private final ChatLanguageModel chatLanguageModel;

    public DecisionAgent(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }
    @Override
    public String getId() { return "decision"; }

    @Override
    public Function<Map<String, Object>, Object> getInputFunction() {
        return context -> {
            String weather = ((Map<String, String>) context.get("weather")).get("temperature");
            String news = ((Map<String, String>) context.get("news")).get("summary");
            return "Weather: " + weather + ", News: " + news;
        };
    }

    @Override
    public Function<Object, Object> getOutputFunction() {
        return output -> "Final decision: " + output;
    }

    @Override
    public Object execute(Object input) {
        DecisionService service = AiServices.builder(DecisionService.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
        return service.makeDecision((String) input);
    }

    interface DecisionService {
        String makeDecision(String context);
    }
}