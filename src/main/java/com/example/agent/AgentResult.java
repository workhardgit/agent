package com.example.agent;

public record AgentResult(
        String agentId,
        boolean success,
        Object output, // 结构化输出
        long timestamp
) {}