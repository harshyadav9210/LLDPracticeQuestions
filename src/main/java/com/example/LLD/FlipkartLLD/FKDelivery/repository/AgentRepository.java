package com.example.LLD.FlipkartLLD.FKDelivery.repository;

import com.example.LLD.FlipkartLLD.FKDelivery.entity.Agent;

import java.util.*;

public class AgentRepository {
    private final Map<String, Agent> agents = new LinkedHashMap<>();

    public boolean exists(String agentName) {
        return agents.containsKey(agentName);
    }

    public Agent get(String agentName) {
        return agents.get(agentName);
    }

    public void add(Agent agent) {
        agents.put(agent.getAgentName(), agent);
    }

    /** Get all agents that can deliver to a given pincode, sorted by name. */
    public List<Agent> getEligibleAgents(String pincode) {
        List<Agent> eligible = new ArrayList<>();
        for (Agent a : agents.values()) {
            if (a.canDeliver(pincode)) eligible.add(a);
        }
        eligible.sort((a, b) -> a.getAgentName().compareTo(b.getAgentName()));
        return eligible;
    }
}

