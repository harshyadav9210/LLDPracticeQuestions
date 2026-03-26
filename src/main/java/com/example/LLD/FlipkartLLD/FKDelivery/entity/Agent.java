package com.example.LLD.FlipkartLLD.FKDelivery.entity;

import java.util.LinkedHashSet;
import java.util.Set;

public class Agent {
    private final String agentName;
    private final Set<String> pincodes;     // pincodes this agent can deliver to
    private String freeAt;                  // timestamp when agent becomes free (null = free now)

    public Agent(String agentName, String pincode) {
        this.agentName = agentName;
        this.pincodes = new LinkedHashSet<>();
        this.pincodes.add(pincode);
        this.freeAt = null;
    }

    public String getAgentName()    { return agentName; }
    public Set<String> getPincodes() { return pincodes; }
    public String getFreeAt()       { return freeAt; }

    public boolean canDeliver(String pincode) {
        return pincodes.contains(pincode);
    }

    public boolean addPincode(String pincode) {
        return pincodes.add(pincode);   // returns false if already present
    }

    /**
     * Is the agent free at the given time?
     * Free if freeAt is null OR time >= freeAt (lexicographic comparison works for our time format).
     */
    public boolean isFreeAt(String time) {
        return freeAt == null || time.compareTo(freeAt) >= 0;
    }

    public void setFreeAt(String time) {
        this.freeAt = time;
    }
}

