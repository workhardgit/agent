package com.example.workflow;

import com.example.agent.AgentResult;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class WorkflowEngine {

    public Map<String, Object> execute(Workflow workflow) {
        Map<String, AgentResult> results = new ConcurrentHashMap<>();
        Map<String, Object> globalContext = new ConcurrentHashMap<>();

        // 初始化：找出所有入度为0的节点（起始节点）
        Set<String> readyNodes = workflow.getNodes().stream()
                .map(Node::getId)
                .filter(nodeId -> workflow.getPredecessors(nodeId).isEmpty())
                .collect(Collectors.toSet());

        Queue<String> queue = new LinkedList<>(readyNodes);

        while (!queue.isEmpty()) {
            String currentId = queue.poll();
            Node currentNode = workflow.getNode(currentId);

            // 执行当前 Agent
            AgentResult result = currentNode.getAgent().run(globalContext);
            results.put(currentId, result);
            if (result.success()) {
                globalContext.put(currentId, result.output());
            }

            // 检查后继节点是否可以触发
            for (Edge edge : workflow.getEdges()) {
                if (!edge.getFrom().equals(currentId)) continue;

                String successorId = edge.getTo();
                Set<String> preds = workflow.getPredecessors(successorId);

                // 判断是否满足逻辑条件
                if (canTrigger(successorId, preds, results, workflow.getNode(successorId).getLogicType())) {
                    queue.offer(successorId);
                }
            }
        }

        return globalContext;
    }

    private boolean canTrigger(String nodeId, Set<String> predecessors,
                               Map<String, AgentResult> results, LogicType logicType) {
        List<AgentResult> predResults = predecessors.stream()
                .map(results::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 如果还没收集全前置结果，不能触发
        if (predResults.size() != predecessors.size()) {
            return false;
        }

        switch (logicType) {
            case AND:
                return predResults.stream().allMatch(AgentResult::success);
            case OR:
                return predResults.stream().anyMatch(AgentResult::success);
            case NOT:
                // NOT 通常用于单个前置：只有当前置失败时才触发
                if (predecessors.size() != 1) {
                    throw new IllegalArgumentException("NOT logic must have exactly one predecessor");
                }
                return !predResults.get(0).success();
            default:
                throw new UnsupportedOperationException("Unsupported logic: " + logicType);
        }
    }
}