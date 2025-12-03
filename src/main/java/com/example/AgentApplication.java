package com.example;

import com.example.agent.DecisionAgent;
import com.example.agent.NewsAgent;
import com.example.agent.WeatherAgent;
import com.example.workflow.LogicType;
import com.example.workflow.Node;
import com.example.workflow.Workflow;
import com.example.workflow.WorkflowEngine;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Map;

@SpringBootApplication(scanBasePackages = {"com.example.*"})
public class AgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(WeatherAgent weatherAgent,
                           NewsAgent newsAgent,
                           DecisionAgent decisionAgent,
                           WorkflowEngine engine) {
        return args -> {
            // 构建 DAG
            Workflow wf = new Workflow("demo-workflow");

            wf.addNode(new Node("weather", weatherAgent, LogicType.AND));
            wf.addNode(new Node("news", newsAgent, LogicType.AND));
            wf.addNode(new Node("decision", decisionAgent, LogicType.AND));

            // weather → decision
            wf.addEdge("weather", "decision");
            // news → decision
            wf.addEdge("news", "decision");

            // 执行
            Map<String, Object> result = engine.execute(wf);

            System.out.println("Workflow completed!");
            System.out.println("Decision: " + result.get("decision"));
        };
    }
}
