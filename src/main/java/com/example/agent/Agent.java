package com.example.agent;

import java.util.Map;
import java.util.function.Function;

public interface Agent {
    String getId();

    // 输入函数：从上下文生成输入
    Function<Map<String, Object>, Object> getInputFunction();

    // 输出函数：将大模型结果转为结构化输出
    Function<Object, Object> getOutputFunction();

    // 执行核心逻辑（含 LLM + Tool Use）
    Object execute(Object input);

    // 默认执行流程
    default AgentResult run(Map<String, Object> context) {
        try {
            Object input = getInputFunction().apply(context);
            Object rawOutput = execute(input);
            Object structuredOutput = getOutputFunction().apply(rawOutput);
            return new AgentResult(getId(), true, structuredOutput, System.currentTimeMillis());
        } catch (Exception e) {
            return new AgentResult(getId(), false, e.getMessage(), System.currentTimeMillis());
        }
    }
}