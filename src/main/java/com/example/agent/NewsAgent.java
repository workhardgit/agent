package com.example.agent;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Function;

@Component
public class NewsAgent implements Agent {
    private final ChatLanguageModel chatLanguageModel;

    public NewsAgent(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }
    @Override
    public String getId() { return "news"; }

    @Override
    public Function<Map<String, Object>, Object> getInputFunction() {
        return context -> "AI";
    }

    @Override
    public Function<Object, Object> getOutputFunction() {
        return output -> Map.of("summary", "Major breakthrough in AI");
    }

    @Override
    public Object execute(Object input) {
        NewsService service = AiServices.builder(NewsService.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
        return service.summarizeNews((String) input);
    }

    interface NewsService {
        String summarizeNews(String topic);
    }
}