package com.example.workflow;

import java.util.*;

public class Workflow {
    private final String id;
    private final Map<String, Node> nodes = new HashMap<>();
    private final List<Edge> edges = new ArrayList<>(); // 存储所有边
    private final Map<String, Set<String>> predecessors = new HashMap<>();

    public Workflow(String id) {
        this.id = id;
    }

    public void addNode(Node node) {
        nodes.put(node.getId(), node);
        predecessors.putIfAbsent(node.getId(), new HashSet<>());
    }

    public void addEdge(String from, String to) {
        Edge edge = new Edge(from, to);
        edges.add(edge); //  保存到 edges 列表
        predecessors.computeIfAbsent(to, k -> new HashSet<>()).add(from);
    }

    public List<Edge> getEdges() {
        return new ArrayList<>(edges);
    }

    public Node getNode(String nodeId) {
        return nodes.get(nodeId);
    }

    public Set<String> getPredecessors(String nodeId) {
        return predecessors.getOrDefault(nodeId, Set.of());
    }

    public Collection<Node> getNodes() {
        return nodes.values();
    }

    public String getId() {
        return id;
    }
}