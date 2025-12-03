package com.example.workflow;

import com.example.agent.Agent;

public class Node {
    private final String id;
    private final Agent agent;
    private final LogicType logicType; // 用于判断前置条件如何组合

    public Node(String id, Agent agent, LogicType logicType) {
        this.id = id;
        this.agent = agent;
        this.logicType = logicType;
    }

    public String getId() { return id; }
    public Agent getAgent() { return agent; }
    public LogicType getLogicType() { return logicType; }
}