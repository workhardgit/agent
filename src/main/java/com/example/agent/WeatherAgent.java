package com.example.agent;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Function;

@Component
public class WeatherAgent implements Agent {
    private final ChatLanguageModel chatLanguageModel;

    public WeatherAgent(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }

    @Override
    public String getId() {
        return "weather";
    }

    @Override
    public Function<Map<String, Object>, Object> getInputFunction() {
        return context -> context.getOrDefault("location", "Beijing");
    }

    @Override
    public Function<Object, Object> getOutputFunction() {
        return output -> Map.of("temperature", ((String) output).contains("hot") ? "high" : "low");
    }

    @Override
    public Object execute(Object input) {
        WeatherService service = AiServices.builder(WeatherService.class)
                .chatLanguageModel(chatLanguageModel)
                .tools(new WeatherTool())
                .build();
        return service.getWeather((String) input);
    }

    interface WeatherService {
        String getWeather(String location);
    }

    static class WeatherTool {
        String getCurrentWeather(String city) {
            // 模拟调用
            return "It is sunny and hot in " + city;
        }
    }
}