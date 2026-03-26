package com.example.LLD.FlipkartLLD.FKDelivery.service;

import com.example.LLD.FlipkartLLD.FKDelivery.entity.Agent;
import com.example.LLD.FlipkartLLD.FKDelivery.entity.Order;
import com.example.LLD.FlipkartLLD.FKDelivery.repository.AgentRepository;
import com.example.LLD.FlipkartLLD.FKDelivery.repository.OrderRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DeliveryService {
    private final OrderRepository orderRepo;
    private final AgentRepository agentRepo;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd, HH:mm");

    public DeliveryService(OrderRepository orderRepo, AgentRepository agentRepo) {
        this.orderRepo = orderRepo;
        this.agentRepo = agentRepo;
    }

    // --------- CREATE ORDER (non-scheduled) ---------

    public String createOrder(String orderName, String pincode, String creationTime) {
        if (orderRepo.exists(orderName)) return "ORDER_ALREADY_EXISTS";
        orderRepo.add(new Order(orderName, pincode, creationTime));
        return "ORDER_CREATED";
    }

    // --------- CREATE SCHEDULED ORDER ---------

    public String createOrderScheduled(String orderName, String pincode, String scheduledStartTime, int durationMinutes) {
        if (orderRepo.exists(orderName)) return "ORDER_ALREADY_EXISTS";
        if (durationMinutes <= 0) return "INVALID_SCHEDULE";
        orderRepo.add(new Order(orderName, pincode, scheduledStartTime, durationMinutes));
        return "ORDER_CREATED";
    }

    // --------- CREATE AGENT ---------

    public String createAgent(String agentName, String pincode) {
        if (agentRepo.exists(agentName)) return "AGENT_ALREADY_EXISTS";
        agentRepo.add(new Agent(agentName, pincode));
        return "AGENT_CREATED";
    }

    // --------- ADD AGENT PINCODE (bonus: multi-pincode) ---------

    public String addAgentPincode(String agentName, String pincode) {
        Agent agent = agentRepo.get(agentName);
        if (agent == null) return "AGENT_NOT_FOUND";
        if (!agent.addPincode(pincode)) return "PINCODE_ALREADY_PRESENT";
        return "PINCODE_ADDED";
    }

    // --------- EXECUTE DELIVERY DRIVER ---------

    public List<String> execute() {
        // 1. Get all pending orders, sort by orderingTime ASC, then orderName ASC
        List<Order> pending = orderRepo.getPendingOrders();
        pending.sort((a, b) -> {
            int cmp = a.getOrderingTime().compareTo(b.getOrderingTime());
            if (cmp != 0) return cmp;
            return a.getOrderName().compareTo(b.getOrderName());
        });

        // 2. Plan deliveries: assign each order to an agent
        //    Each event: (eventTime, assignmentIndex, type, orderName, agentName, pincode, scheduled)
        List<DeliveryEvent> events = new ArrayList<>();
        int assignmentIndex = 0;

        for (Order order : pending) {
            List<Agent> eligible = agentRepo.getEligibleAgents(order.getPincode());
            if (eligible.isEmpty()) continue;   // no agent for this pincode, skip

            // Find the earliest time any eligible agent is free
            String earliestAllowed = order.getOrderingTime();
            String bestFreeTime = null;
            Agent bestAgent = null;

            for (Agent agent : eligible) {
                String agentFreeTime;
                if (agent.isFreeAt(earliestAllowed)) {
                    agentFreeTime = earliestAllowed;
                } else {
                    agentFreeTime = agent.getFreeAt();
                }

                if (bestFreeTime == null
                        || agentFreeTime.compareTo(bestFreeTime) < 0
                        || (agentFreeTime.compareTo(bestFreeTime) == 0
                            && agent.getAgentName().compareTo(bestAgent.getAgentName()) < 0)) {
                    bestFreeTime = agentFreeTime;
                    bestAgent = agent;
                }
            }

            // Determine actual pickup and completion times
            String actualPickupTime = bestFreeTime;
            String completionTime;

            if (order.isScheduled()) {
                completionTime = addMinutes(actualPickupTime, order.getDurationMinutes());
                bestAgent.setFreeAt(completionTime);    // busy until completion
            } else {
                completionTime = actualPickupTime;      // instant delivery
                // Non-scheduled: agent does NOT become busy (zero duration)
            }

            assignmentIndex++;
            order.markDelivered();

            // Create pickup event
            events.add(new DeliveryEvent(
                    actualPickupTime, assignmentIndex, 0, // 0 = pickup
                    order.getOrderName(), bestAgent.getAgentName(),
                    order.getPincode(), order.isScheduled()));

            // Create completion/delivery event
            events.add(new DeliveryEvent(
                    completionTime, assignmentIndex, 1, // 1 = completion
                    order.getOrderName(), bestAgent.getAgentName(),
                    order.getPincode(), order.isScheduled()));
        }

        // 3. Sort events by the deterministic ordering rules
        events.sort((a, b) -> {
            int cmp = a.eventTime.compareTo(b.eventTime);
            if (cmp != 0) return cmp;
            cmp = Integer.compare(a.assignmentIndex, b.assignmentIndex);
            if (cmp != 0) return cmp;
            cmp = Integer.compare(a.eventType, b.eventType);    // pickup before completion
            if (cmp != 0) return cmp;
            cmp = a.orderName.compareTo(b.orderName);
            if (cmp != 0) return cmp;
            return a.agentName.compareTo(b.agentName);
        });

        // 4. Format log lines
        List<String> logs = new ArrayList<>();
        for (DeliveryEvent e : events) {
            if (e.eventType == 0) {
                // Pickup
                logs.add(e.agentName + " has picked up " + e.orderName + " at " + e.eventTime);
            } else {
                // Completion
                if (e.scheduled) {
                    logs.add(e.agentName + " has completed delivery of " + e.orderName
                            + " to " + e.pincode + " at " + e.eventTime);
                } else {
                    logs.add(e.agentName + " has delivered " + e.orderName
                            + " to " + e.pincode + " at " + e.eventTime);
                }
            }
        }

        return logs;
    }

    // --------- TIME ARITHMETIC ---------

    private String addMinutes(String timestamp, int minutes) {
        LocalDateTime dt = LocalDateTime.parse(timestamp, FMT);
        dt = dt.plusMinutes(minutes);
        return dt.format(FMT);
    }

    // --------- INTERNAL EVENT RECORD ---------

    private static class DeliveryEvent {
        final String eventTime;
        final int assignmentIndex;
        final int eventType;        // 0 = pickup, 1 = completion
        final String orderName;
        final String agentName;
        final String pincode;
        final boolean scheduled;

        DeliveryEvent(String eventTime, int assignmentIndex, int eventType,
                      String orderName, String agentName, String pincode, boolean scheduled) {
            this.eventTime = eventTime;
            this.assignmentIndex = assignmentIndex;
            this.eventType = eventType;
            this.orderName = orderName;
            this.agentName = agentName;
            this.pincode = pincode;
            this.scheduled = scheduled;
        }
    }
}

